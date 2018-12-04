# This dockerfile is to render the RAML contract as an interactive api-console

FROM alpine
MAINTAINER Steven Gonsalvez "steven.gonsalvez@mnscorp.net"

RUN apk add --update bash && rm -rf /var/cache/apk/*
#
# install Node & Git
#
RUN apk add --update nodejs=10.13.0-r0 npm=10.13.0-r0 git --repository http://dl-3.alpinelinux.org/alpine/edge/main/ --allow-untrusted \
        && rm -rf /var/cache/apk/*

# Install
RUN npm install -g api-console-cli@1.0.8

# Define working directory.
WORKDIR /data

COPY /resources/contract/raml/ /data/raml

# increase node heap memory and run api-console build
RUN export NODE_OPTIONS=--max_old_space_size=8192 \
        && api-console build -a /data/raml/api.raml -t "RAML 1.0" -n "5.0.0-preview-1"
		
EXPOSE 8000

#RUN api-console serve build/
ENTRYPOINT ["api-console", "serve", "-H", "0.0.0.0", "-p", "8081", "build"]
