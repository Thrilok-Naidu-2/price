# This dockerfile is to render the RAML contract as an interactive api-console

FROM alpine
MAINTAINER Steven Gonsalvez "steven.gonsalvez@mnscorp.net"

RUN apk add --update bash && rm -rf /var/cache/apk/*
#
# install Node & Git
#
RUN apk add --update nodejs nodejs-npm git \
        && rm -rf /var/cache/apk/*


# Install
RUN npm install -g api-console-cli@0.2.12

# Define working directory.
WORKDIR /data

COPY /resources/contract/raml/ /data/raml

RUN api-console build /data/raml/api.raml

EXPOSE 8000

#RUN api-console serve build/
ENTRYPOINT ["api-console", "serve", "-H", "0.0.0.0", "-p", "8081", "build"]
