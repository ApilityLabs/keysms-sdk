# KeySMS HTTPS API

Send requests directly to `https://app.keysms.no` on port 443. Update any existing HTTP URLs in your client configuration.

## Request signing

In order to gain authentication to act on behalf of a KeySMS user, each request must be signed.
Every user can generate an API key in the App itself, and this secret key is in time inputted into your application along with the username.
Request signing happens by signing the JSON data string, and a signed request requires three parameters : `signature`,`username` and `payload`.
`Payload` refers to the entire payload you would normally send in the HTTP POST request. The post data must be JSON encoded.
The following straight forward PHP code describes the required post data:

    $payload = json_encode($payloadArray);
    $postFields = array(
        'signature' => md5($payload . $secretKey),
        'username' => $username,
        'payload' => $payload
    );

## API methods

Set `USERNAME` to your API username and `SIGNATURE` to the signature for the exact JSON string in each example.

### Send message (POST /messages)

Supports the following arguments:

* `message` **required** UTF-8 encoded message
* `receivers` **required** Array of receivers
* `sender` **required** Which of the accounts receivers to send from
* `time` A timestamp in the future to send at. Defaults to now
* `date` A date in the future to send at. Defaults to today

```sh
curl https://app.keysms.no/messages \
  --data-urlencode 'payload={"message":"Hello world","receivers":["99999999"],"sender":"Example"}' \
  --data-urlencode "signature=$SIGNATURE" \
  --data-urlencode "username=$USERNAME"
```

#### Errors
The following errors may be returned

### Get account info (POST /auth/current.json)

Supports the following arguments:

* `user`        bool Return information about logged in user
* `account`     bool Return information about account for logged in user
* `contacts`    bool Return the _full_ contact list
* `groups`      bool Return groups
* `aliases`     bool Return aliases
* `keywords`    bool Return keywords

```sh
curl https://app.keysms.no/auth/current.json \
  --data-urlencode 'payload={"user":true,"account":true}' \
  --data-urlencode "signature=$SIGNATURE" \
  --data-urlencode "username=$USERNAME"
```

## Clients

* [PHP Documentation][php]
* [C# Documentation][c#]
* [Java Documentation][Java]

[php]: /PHP "PHP Documentation"
[C#]: /C%23/ "C# Documentation"
[Java]: /Java/ "Java Documentation"
