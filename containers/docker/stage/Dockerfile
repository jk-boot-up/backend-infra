# The packing list for the trunk. Every line makes one layer; what changes most often comes last.
FROM busybox:1.38.0
RUN adduser -D puppeteer && mkdir /book && chown puppeteer /book
COPY start.sh /start.sh
COPY play.txt /www/play.txt

# Not as root: whoever breaks in is only a puppeteer.
USER puppeteer
EXPOSE 8080
CMD ["sh", "/start.sh"]
