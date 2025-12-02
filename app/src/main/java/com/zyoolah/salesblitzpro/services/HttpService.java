package com.zyoolah.salesblitzpro.services;

import android.util.Log;

import com.squareup.okhttp.HttpUrl;
import com.squareup.okhttp.MediaType;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.RequestBody;
import com.squareup.okhttp.Response;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class HttpService {

    private final String BASE_URL = "https://kf8lqn-ip-41-60-70-190.tunnelmole.net/api/v2/sync/";
    //private final String BASE_URL = "http://prodistro.zyoo.la:8088/api/v2/sync/";
    //private final String BASE_URL = "http://192.168.137.217:8080/api/v2/sync/";
    private final OkHttpClient client;
    private final ExecutorService executorService;

    public interface HttpCallback {
        void onSuccess(String response);
        void onFailure(Exception e);
    }

    public HttpService() {

        // Configure OkHttpClient with timeouts

        client = new OkHttpClient();
        client.setConnectTimeout(180, TimeUnit.SECONDS);
        client.setReadTimeout(180, TimeUnit.SECONDS);
        client.setWriteTimeout(180, TimeUnit.SECONDS);

        // Create a cached thread pool that reuses threads and creates new ones as needed
        executorService = Executors.newCachedThreadPool();
    }

    /**
     * Perform an HTTP GET request asynchronously with callback
     * @param url The endpoint to append to the base URL
     * @param params Query parameters to append to the URL
     * @param callback Callback to receive the response or error
     */
    public void getRequestAsync(final String url, final Map<String, String> params, final HttpCallback callback) {
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String response = getRequest(url, params);
                    callback.onSuccess(response);
                } catch (Exception e) {
                    callback.onFailure(e);
                }
            }
        });
    }

    /**
     * Perform an HTTP GET request with Future for result handling
     * @param url The endpoint to append to the base URL
     * @param params Query parameters to append to the URL
     * @return Future with the response string
     */
    public Future<String> getRequestFuture(final String url, final Map<String, String> params) {
        return executorService.submit(new Callable<String>() {
            @Override
            public String call() throws Exception {
                return getRequest(url, params);
            }
        });
    }

    /**
     * Perform an HTTP POST request asynchronously with callback
     * @param url The endpoint to append to the base URL
     * @param params Form parameters to include in the request body
     * @param callback Callback to receive the response or error
     */
    public void postRequestAsync(final String url, final Map<String, String> params, final HttpCallback callback) {
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String response = postRequest(url, params);
                    callback.onSuccess(response);
                } catch (Exception e) {
                    //callback.onFailure(e);
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Perform an HTTP POST request with Future for result handling
     * @param url The endpoint to append to the base URL
     * @param params Form parameters to include in the request body
     * @return Future with the response string
     */
    public Future<String> postRequestFuture(final String url, final Map<String, String> params) {
        return executorService.submit(new Callable<String>() {
            @Override
            public String call() throws Exception {
                return postRequest(url, params);
            }
        });
    }

    /**
     * Perform an HTTP GET request
     * @param url The endpoint to append to the base URL
     * @param params Query parameters to append to the URL
     * @return Response body as string
     * @throws IOException If the request fails
     */
    public String getRequest(String url, Map<String, String> params) throws IOException {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(BASE_URL + url).newBuilder();

        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
            }
        }

        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .get()
                .build();

        Response response = client.newCall(request).execute();
        if (!response.isSuccessful()) {
            throw new IOException("Unexpected response code: " + response);
        }

        if (response.body() == null) {
            throw new IOException("Response body is null");
        }

        String res = response.body().string();
        Log.i("HttpService", "GET Response: " + res);
        return res;
    }

    /**
     * Perform an HTTP POST request
     * @param url The endpoint to append to the base URL
     * @param params Form parameters to include in the request body
     * @return Response body as string
     * @throws IOException If the request fails
     */
    public String postRequest(String url, Map<String, String> params) throws IOException, JSONException {
        // Convert parameters to JSON
        JSONObject jsonObject = new JSONObject();
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                jsonObject.put(entry.getKey(), entry.getValue());
            }
        }

        // Set JSON as the request body
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody jsonBody = RequestBody.create(JSON, jsonObject.toString());

        Request request = new Request.Builder()
                .url(BASE_URL + url)
                .post(jsonBody)
                .build();

        Response response = client.newCall(request).execute();
        if (!response.isSuccessful()) {
            throw new IOException("Unexpected response code: " + response);
        }

        if (response.body() == null) {
            throw new IOException("Response body is null");
        }

        String res = response.body().string();
        Log.i("HttpService", "POST Response: " + res);
        return res;

    }

    /**
     * Shutdown the executor service
     * Should be called when the app is closing or the service is no longer needed
     */
    public void shutdown() {
        if (!executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}