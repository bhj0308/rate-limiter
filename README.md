For purposes of researching syntaxs and algorithms of Token Bucket, Claude free version was used.

1. Prompt: Give me all the number types and ways to implement time(seconds) in java with proper syntax

2. Prompt: Give me more algorithmic information on what Token Bucket is and how it can be used to rate limit multiple API calls

3. Prompt: What is the exact difference of system.nanoTime and system.currentTimeMillis ? other than the nanosecond vs millisecond, is there any reason why I should use one over the other?

4. Prompt: Because im using a rate limiter, it depends on accurate elapsed time measurement to refill tokens consistently and avoid timing errors due to clock shifts such as daylight savings, is nanoTime a better choice than the currentTiemMillis for being monotonic?

5. Prompt: How would I parse and access the informations from a json file ? using Java package.

one unclear explanation about below

/\*\*

- POJO representing the reponse to a rate limit check.
-
- @param message An message to be included in the response. This can be empty, but not {@code null}
- @param allowed Whether or not the request should be allowed according to the rate limit check.
- @param requestsRemaining The number of remaining requests like this that would be allowed.
  \*/
  record LimitResponse(@NonNull String message, boolean allowed, int requestsRemaining) {}

In param requestsRemaining, is this going to be the current requestsRemaining AFTER or BEFORE the current call?

because now we have two possible unclear HTTP response.

If we assume that requestsRemaining value is the remaining value "After" the call of the current Call.

{"message":"Rate limit exceeded","allowed":false,"requestsRemaining":0}
meaning = Tokens exhausted; request denied.
vs

{"message":"Request allowed","allowed":true,"requestsRemaining":0}
meaning = Last token consumed, none left afterwards.
Unless this is okay for our structure.
