package example;

/**
 * Method for invoking KeySMS
 * @package controller
 * @author Oyvind Kvalnes / oyvind.kvalnes@keyteq.no
 * @since 10.03.2011
 */

import controller.*;
public class example {

	public static void main(String[] args)
	{
		// Read credentials from environment variables rather than hardcoding them
		String userName 	= System.getenv("KEYSMS_USERNAME");		// Username used to authenticate with
		String apiKey		= System.getenv("KEYSMS_API_KEY");		// API key obtained through settings at app.keysms.no
		if (userName == null || userName.trim().isEmpty() || apiKey == null || apiKey.trim().isEmpty()) {
			System.err.println("Error: KEYSMS_USERNAME and KEYSMS_API_KEY environment variables must be set.");
			System.exit(1);
		}
		String message 		= "SMS to myself";
		String[] receivers 	= {"99999999"};
		//String[] receivers 	= {"99999998", "99999999"};			// Could be several receivers
		String date 		= "2011-03-10";							// If prior to today's date - assumes date == today.
		String time			= "16:00";								// Time converted downwards to nearest quarter. eg 14:41 => 14:30

		// Instantiate KeySMS and send SMS
		KeySMS keySms 		= new KeySMS();
		keySms.auth(userName, apiKey);								// Define what user to authenticate with.
//		Object response = keySms.sms(message, receivers, date, time);
		Object response = keySms.sms(message, receivers);
		// Avoid logging full response payloads containing SMS bodies/phone numbers in production
		System.out.println(response != null ? "Request completed." : "Request failed.");
	}

}
