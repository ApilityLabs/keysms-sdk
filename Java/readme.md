## Java Client

The client sends requests to `https://app.keysms.no` by default.

To upgrade, replace [KeySMS.class](bin/controller/KeySMS.class) or rebuild your application with the updated [KeySMS.java](src/controller/KeySMS.java). Remove any override that sets the `scheme` option to `http`. Use a Java runtime configured for TLS 1.2 or later.

### Send message

``` java
String userName     = "98800000"; // Username used to authenicate with
String apiKey       = "..."; // API key. Key is obtained through "Min side" at app.keysms.no
String message      = "SMS to myself";
String[] recievers  = {"98855555"}; // Could be several receivers ({"98800000",.....,"91555555"})
String date         = "2011-03-10"; // If prior to todays date - assumes date == today.
String time         = "16:00"; // Time converted downwards to nearest quarter. eg 14:41 => 14:30

// Instantiate KeySMS client and send SMS
KeySMS keySms = new KeySMS();
keySms.auth(userName, apiKey); // Define what user to authenticate with.
Object response = keySms.sms(message, recievers, date, time); // Send SMS to recievers. Returnes response from server. Date and time are optional.
System.out.println(response);
```

This produces output along the lines of :
    {"ok":true,"message":{"sent":true,"updated":"2011-03-16 12:02:29","parts":{"total":1,"parts":["SMS to myself"]},
    "_id":"4d8098c5c3b399b23e123006","created":"2011-03-16 12:02:29","message":"SMS to myself",
    "receivers":[{"number":"98800000","deliverystatus":0,"nextgwsynctime":1300273469}],
    "sender":"98800000","timed":null},"quantity":1,"cost":0.49,"smsPrice":0.49}

