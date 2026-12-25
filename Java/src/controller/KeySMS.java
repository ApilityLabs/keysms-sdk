/**
* KeySMS API client.
*
* @copyright Keyteq AS
* @author Oyvind Kvalnes <oyvind.kvalnes@keyteq.no>
* @since 10.03.2011
*/

package controller;

import org.json.simple.*;
import java.math.BigInteger;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.io.UnsupportedEncodingException;

public class KeySMS
{
	private static final int CONNECT_TIMEOUT_MS = 10000;
	private static final int READ_TIMEOUT_MS = 30000;

	private HashMap<String, Serializable> options;
	private String message;

	/**
	 * Constructor, defines what address to connect to and other options
	 */
	public KeySMS()
	{
		this.options = new HashMap<String, Serializable>();
		this.options.put("host", "app.keysms.no");
		this.options.put("scheme", "https");
	}

	/**
	 * Define what user to auth with. All actions taken will be tied to this user in KeySMS
	 */
	public void auth(String userName, String apiKey)
	{
		if (userName == null || userName.trim().isEmpty() || apiKey == null || apiKey.trim().isEmpty()) {
			throw new IllegalArgumentException("Username and API key must not be null or empty");
		}
		HashMap<String, String> auth = new HashMap<String, String>();
		auth.put("username", userName);
		auth.put("apiKey", apiKey);
		options.put("auth", auth);
	}

	/**
	 * Send an SMS.
	 */
	public Object sms(String message, String[] receivers)
	{
		return this.sms(message, receivers, null, null);
	}

	/**
	 * Send an SMS some time in the future.
	 */
	public Object sms(String message, String[] receivers, String date, String time) {
		this.message = message;
		String response = this.call("/messages", receivers, date, time);
		return response;
	}

	/**
	 * Abstracts making HTTPS calls to the KeySMS API
	 */
	private String call(String inputUrl, String[] receivers, String date, String time)
	{
		JSONArray jsonArray = new JSONArray();
		for (String tlf : receivers)
		{
			jsonArray.add(tlf);
		}
		JSONObject jsonPayload = new JSONObject();
		jsonPayload.put("message", message);
		jsonPayload.put("receivers", jsonArray);
		jsonPayload.put("date", date);
		jsonPayload.put("time", time);

		String host = (String) options.get("host");
		String scheme = (String) options.get("scheme");
		if (!"https".equalsIgnoreCase(scheme)) {
			throw new IllegalStateException("Only HTTPS is supported for KeySMS API requests");
		}
		String requestURL = "https://" + host + inputUrl;
		String signature = this.sign(jsonPayload);
		String username = (String) ((HashMap) options.get("auth")).get("username");

		String data;
		OutputStreamWriter writer = null;
		BufferedReader reader = null;
		try {
			data = "payload=" + URLEncoder.encode(jsonPayload.toString(), "UTF-8") +
					"&signature=" + URLEncoder.encode(signature, "UTF-8") +
					"&username=" + URLEncoder.encode(username, "UTF-8");

			URL url = new URL(requestURL);
			URLConnection conn = url.openConnection();
			conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
			conn.setReadTimeout(READ_TIMEOUT_MS);
			conn.setDoOutput(true);
			writer = new OutputStreamWriter(conn.getOutputStream(), "UTF-8");

			writer.write(data);
			writer.flush();

			StringBuffer answer = new StringBuffer();
			reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
			String line;
			while ((line = reader.readLine()) != null) {
				answer.append(line);
			}

			return answer.toString();

		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		} catch (MalformedURLException ex) {
			ex.printStackTrace();
		} catch (IOException ex) {
			ex.printStackTrace();
		} finally {
			if (writer != null) {
				try { writer.close(); } catch (IOException ignored) {}
			}
			if (reader != null) {
				try { reader.close(); } catch (IOException ignored) {}
			}
		}

		return null;
	}

	/**
	 * Create signature string based on payload
	 */
	public String sign(JSONObject json) {
		String stringToEncode = json.toString() + (String) ((HashMap) options.get("auth")).get("apiKey");

		try {
			MessageDigest md5 = java.security.MessageDigest.getInstance("MD5");
			md5.update(stringToEncode.getBytes("UTF-8"));

			byte[] digest = md5.digest();
			BigInteger bigInt = new BigInteger(1, digest);
			String hashtext = bigInt.toString(16);
			while (hashtext.length() < 32) {
				hashtext = "0" + hashtext;
			}

			return hashtext;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
}
