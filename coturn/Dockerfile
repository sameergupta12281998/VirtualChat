FROM coturn/coturn:4.6.3-r2
COPY turnserver.conf /etc/coturn/turnserver.conf
EXPOSE 3478/tcp 3478/udp
CMD ["-c", "/etc/coturn/turnserver.conf"]
