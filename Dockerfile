# This dockerfile is to render the RAML contract as an interactive api-console

FROM alpine
MAINTAINER Steven Gonsalvez "steven.gonsalvez@mnscorp.net"

#
# install Node & Git
#
RUN apk add --update nodejs nodejs-npm git \
		&& rm -rf /var/cache/apk/*


# Install Bower, Grunt
RUN npm install -g bower grunt-cli

# Define working directory.
WORKDIR /data

#
# download the specified (API_CONSOLE_VERSION) version of RAML api:Console
#
ENV API_CONSOLE_VERSION v4.0.0
RUN git clone --depth 1 --branch $API_CONSOLE_VERSION https://github.com/mulesoft/api-console.git /data \
        && mkdir /data/dist/apis \
        && rm -rf /data/dist/examples \
        && rm -rf /data/src \
        && rm -rf /data/test \
        && rm -rf /data/.git

COPY webservice/src/main/resources/contract/raml/ /data/dist/apis/

#
# install modules and dependencies with NPM and Bower
#
RUN npm install \
    && sed -i 's/crypto-js\.googlecode\.com\/files/storage\.googleapis\.com\/google-code-archive-downloads\/v2\/code\.google\.com\/crypto-js/g' /data/bower.json \
            && bower install --production --allow-root \
            && npm cache verify \
            && bower cache clean --allow-root

RUN npm install grunt load-grunt-tasks grunt-concurrent grunt-contrib-concat grunt-contrib-copy grunt-css-prefix grunt-contrib-connect@0.9.0 grunt-contrib-watch grunt-angular-templates serve-static grunt-contrib-jshint grunt-contrib-clean --save-dev

#
# add customs files for the API
#
RUN sed -i 's/<raml-initializer><\/raml-initializer>/<raml-console-loader src="apis\/api.raml" options="{ disableRamlClientGenerator: true, disableTryIt: true, resourcesCollapsed: true }"><\/raml-console-loader>/g' /data/dist/index.html
ONBUILD ADD . /data/dist/apis/

EXPOSE 9000
EXPOSE 35729

#
# start Node.js server with Grunt
#
ENTRYPOINT ["grunt", "connect:livereload", "watch"]
