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
RUN npm install -g api-console-cli@1.0.7

# Define working directory.
WORKDIR /data

COPY /resources/contract/raml/ /data/raml

RUN api-console build -a /data/raml/api.raml -t "RAML 1.0" 

EXPOSE 8000

#RUN api-console serve build/
ENTRYPOINT ["api-console", "serve", "-H", "0.0.0.0", "-p", "8081", "build"]
