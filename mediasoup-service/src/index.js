import express from 'express';
import { createServer } from 'http';
import { WebSocketServer } from 'ws';
import * as mediasoup from 'mediasoup';
import { v4 as uuidv4 } from 'uuid';
import dotenv from 'dotenv';

dotenv.config();

const app = express();
app.use(express.json());

const httpServer = createServer(app);
const wss = new WebSocketServer({ server: httpServer, path: '/ws' });

let worker;
const rooms = new Map();

const mediaCodecs = [
  {
    kind: 'audio',
    mimeType: 'audio/opus',
    clockRate: 48000,
    channels: 2,
  },
  {
    kind: 'video',
    mimeType: 'video/VP8',
    clockRate: 90000,
    parameters: { 'x-google-start-bitrate': 1000 },
  },
];

async function createWorker() {
  worker = await mediasoup.createWorker({
    rtcMinPort: Number(process.env.MEDIASOUP_RTC_MIN_PORT || 40000),
    rtcMaxPort: Number(process.env.MEDIASOUP_RTC_MAX_PORT || 40100),
    logLevel: 'warn',
    logTags: ['info', 'ice', 'dtls', 'rtp', 'srtp', 'rtcp'],
  });

  worker.on('died', () => {
    console.error('mediasoup worker died, exiting in 2 seconds...');
    setTimeout(() => process.exit(1), 2000);
  });
}

async function createRoom(roomKey) {
  const router = await worker.createRouter({ mediaCodecs });
  const room = {
    roomKey,
    router,
    peers: new Map(),
  };
  rooms.set(roomKey, room);
  return room;
}

async function createWebRtcTransport(router) {
  const transport = await router.createWebRtcTransport({
    listenInfos: [
      {
        protocol: 'udp',
        ip: process.env.MEDIASOUP_ANNOUNCED_IP || '0.0.0.0',
        announcedAddress: process.env.MEDIASOUP_ANNOUNCED_IP || undefined,
      },
      {
        protocol: 'tcp',
        ip: process.env.MEDIASOUP_ANNOUNCED_IP || '0.0.0.0',
        announcedAddress: process.env.MEDIASOUP_ANNOUNCED_IP || undefined,
      },
    ],
    enableUdp: true,
    enableTcp: true,
    preferUdp: true,
    initialAvailableOutgoingBitrate: 1000000,
  });

  return {
    transport,
    params: {
      id: transport.id,
      iceParameters: transport.iceParameters,
      iceCandidates: transport.iceCandidates,
      dtlsParameters: transport.dtlsParameters,
    },
  };
}

function getOrCreatePeer(room, peerId) {
  if (!room.peers.has(peerId)) {
    room.peers.set(peerId, {
      id: peerId,
      transports: new Map(),
      producers: new Map(),
      consumers: new Map(),
      socket: null,
    });
  }
  return room.peers.get(peerId);
}

function send(ws, action, data = {}) {
  ws.send(JSON.stringify({ action, ...data }));
}

app.get('/health', (_req, res) => {
  res.json({ status: 'ok', rooms: rooms.size });
});

app.post('/rooms', async (req, res) => {
  const roomKey = req.body.roomKey || `room-${uuidv4().slice(0, 8)}`;
  const room = rooms.get(roomKey) || await createRoom(roomKey);
  res.json({ roomKey: room.roomKey, rtpCapabilities: room.router.rtpCapabilities });
});

app.get('/rooms/:roomKey', (req, res) => {
  const room = rooms.get(req.params.roomKey);
  if (!room) {
    return res.status(404).json({ error: 'Room not found' });
  }
  res.json({ roomKey: room.roomKey, peers: room.peers.size });
});

wss.on('connection', (ws) => {
  let currentRoom;
  let currentPeer;

  ws.on('message', async (buffer) => {
    try {
      const msg = JSON.parse(buffer.toString());
      const { action } = msg;

      if (action === 'join') {
        currentRoom = rooms.get(msg.roomKey) || await createRoom(msg.roomKey);
        currentPeer = getOrCreatePeer(currentRoom, msg.peerId);
        currentPeer.socket = ws;
        send(ws, 'joined', {
          roomKey: currentRoom.roomKey,
          rtpCapabilities: currentRoom.router.rtpCapabilities,
        });
        return;
      }

      if (!currentRoom || !currentPeer) {
        send(ws, 'error', { message: 'Peer must join room first' });
        return;
      }

      if (action === 'createWebRtcTransport') {
        const { transport, params } = await createWebRtcTransport(currentRoom.router);
        currentPeer.transports.set(transport.id, transport);
        send(ws, 'webRtcTransportCreated', params);
        return;
      }

      if (action === 'connectWebRtcTransport') {
        const transport = currentPeer.transports.get(msg.transportId);
        await transport.connect({ dtlsParameters: msg.dtlsParameters });
        send(ws, 'webRtcTransportConnected', { transportId: msg.transportId });
        return;
      }

      if (action === 'produce') {
        const transport = currentPeer.transports.get(msg.transportId);
        const producer = await transport.produce({
          kind: msg.kind,
          rtpParameters: msg.rtpParameters,
          appData: { mediaTag: msg.mediaTag || msg.kind },
        });

        currentPeer.producers.set(producer.id, producer);
        producer.on('transportclose', () => currentPeer.producers.delete(producer.id));

        for (const [, peer] of currentRoom.peers) {
          if (peer.id !== currentPeer.id && peer.socket?.readyState === 1) {
            send(peer.socket, 'newProducer', {
              producerId: producer.id,
              peerId: currentPeer.id,
              kind: producer.kind,
            });
          }
        }

        send(ws, 'produced', { producerId: producer.id });
        return;
      }

      if (action === 'consume') {
        const transport = currentPeer.transports.get(msg.transportId);
        if (!currentRoom.router.canConsume({
          producerId: msg.producerId,
          rtpCapabilities: msg.rtpCapabilities,
        })) {
          send(ws, 'error', { message: 'Cannot consume this producer' });
          return;
        }

        const consumer = await transport.consume({
          producerId: msg.producerId,
          rtpCapabilities: msg.rtpCapabilities,
          paused: false,
        });

        currentPeer.consumers.set(consumer.id, consumer);
        consumer.on('transportclose', () => currentPeer.consumers.delete(consumer.id));

        send(ws, 'consumed', {
          consumerId: consumer.id,
          producerId: msg.producerId,
          kind: consumer.kind,
          rtpParameters: consumer.rtpParameters,
        });
        return;
      }

      if (action === 'closeProducer') {
        const producer = currentPeer.producers.get(msg.producerId);
        if (producer) {
          producer.close();
          currentPeer.producers.delete(msg.producerId);
        }
        send(ws, 'producerClosed', { producerId: msg.producerId });
      }
    } catch (error) {
      send(ws, 'error', { message: error.message });
    }
  });

  ws.on('close', () => {
    if (!currentRoom || !currentPeer) return;

    for (const [, producer] of currentPeer.producers) producer.close();
    for (const [, consumer] of currentPeer.consumers) consumer.close();
    for (const [, transport] of currentPeer.transports) transport.close();

    currentRoom.peers.delete(currentPeer.id);
    if (currentRoom.peers.size === 0) {
      rooms.delete(currentRoom.roomKey);
    }
  });
});

const port = Number(process.env.PORT || 3000);

(async () => {
  await createWorker();
  httpServer.listen(port, () => {
    console.log(`mediasoup service listening on ${port}`);
  });
})();
