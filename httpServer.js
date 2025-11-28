'use strict';

import {NativeEventEmitter, NativeModules} from 'react-native';
const Server = NativeModules.HttpServer;
const ServerEventEmitter = new NativeEventEmitter(Server);

module.exports = {
    start: function (port, serviceName, callback) {
        if (port === 80) {
            throw "Invalid server port specified. Port 80 is reserved.";
        }

        Server.start(port, serviceName);
        ServerEventEmitter.addListener('httpServerResponseReceived', callback);
    },

    stop: () => {
        Server.stop();
        ServerEventEmitter.removeAllListeners('httpServerResponseReceived');
    },

    respond: (requestId, code, type, body) => Server.respond(requestId, code, type, body),

    /**
     * Send binary response with base64-encoded body
     * This avoids UTF-8 encoding issues when sending raw bytes
     */
    respondBinary: (requestId, code, type, base64Body) => Server.respondBinary(requestId, code, type, base64Body)
}
