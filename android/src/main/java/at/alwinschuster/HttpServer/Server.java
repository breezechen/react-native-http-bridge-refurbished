package at.alwinschuster.HttpServer;

import fi.iki.elonen.NanoHTTPD;
import fi.iki.elonen.NanoHTTPD.Response.Status;
import com.facebook.react.bridge.ReactContext;
import com.facebook.react.bridge.Arguments;
import com.facebook.react.bridge.WritableMap;
import com.facebook.react.modules.core.DeviceEventManagerModule;

import java.io.ByteArrayInputStream;
import java.util.Map;
import java.util.HashMap;
import java.util.Random;
import android.util.Base64;

import androidx.annotation.Nullable;
import android.util.Log;

public class Server extends NanoHTTPD {
    private static final String TAG = "HttpServer";
    private static final String SERVER_EVENT_ID = "httpServerResponseReceived";

    private ReactContext reactContext;
    private Map<String, Response> responses;

    public Server(ReactContext context, int port) {
        super(port);
        reactContext = context;
        responses = new HashMap<>();

        Log.d(TAG, "Server started");
    }

    @Override
    public Response serve(IHTTPSession session) {
        Log.d(TAG, "Request received!");

        Random rand = new Random();
        String requestId = String.format("%d:%d", System.currentTimeMillis(), rand.nextInt(1000000));

        WritableMap request;
        try {
            request = fillRequestMap(session, requestId);
        } catch (Exception e) {
            return newFixedLengthResponse(
                    Response.Status.INTERNAL_ERROR, MIME_PLAINTEXT, e.getMessage()
            );
        }

        this.sendEvent(reactContext, SERVER_EVENT_ID, request);

        while (responses.get(requestId) == null) {
            try {
                Thread.sleep(10);
            } catch (Exception e) {
                Log.d(TAG, "Exception while waiting: " + e);
            }
        }
        Response response = responses.get(requestId);
        responses.remove(requestId);
        return response;
    }

    public void respond(String requestId, int code, String type, String body) {
        responses.put(requestId, newFixedLengthResponse(Status.lookup(code), type, body));
    }

    /**
     * Respond with binary data (base64-encoded)
     * This avoids UTF-8 encoding issues when sending raw bytes
     */
    public void respondBinary(String requestId, int code, String type, String base64Body) {
        try {
            byte[] data = Base64.decode(base64Body, Base64.DEFAULT);
            ByteArrayInputStream stream = new ByteArrayInputStream(data);
            responses.put(requestId, newFixedLengthResponse(Status.lookup(code), type, stream, data.length));
        } catch (Exception e) {
            Log.e(TAG, "Failed to decode base64 body: " + e.getMessage());
            responses.put(requestId, newFixedLengthResponse(Status.INTERNAL_ERROR, MIME_PLAINTEXT, "Failed to decode binary data"));
        }
    }

    private WritableMap fillRequestMap(IHTTPSession session, String requestId) throws Exception {
        Method method = session.getMethod();
        WritableMap request = Arguments.createMap();

        request.putString("url", session.getUri());
        request.putString("type", method.name());
        request.putString("requestId", requestId);

        // Query parameters
        request.putMap("getData", MapUtil.toWritableMap((Map<String,Object>) (Map)session.getParms()));

        // HTTP Headers
        Map<String, String> headers = session.getHeaders();
        if (headers != null && !headers.isEmpty()) {
            request.putMap("headers", MapUtil.toWritableMap((Map<String,Object>) (Map)headers));
        }

        // POST body
        Map<String, String> files = new HashMap<>();
        session.parseBody(files);
        if (files.size() > 0) {
          request.putString("postData", files.get("postData"));
        }

        return request;
    }

    private void sendEvent(ReactContext reactContext, String eventName, @Nullable WritableMap params) {
        reactContext.getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter.class).emit(eventName, params);
    }
}
