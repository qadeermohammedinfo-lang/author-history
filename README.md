# Author History API

`GET /api/authors/history?author=olalonde` returns a JSON array of strings. The author's bio comes first when available, followed by article titles in the order HackerRank returns them.

## Run locally

The project uses Spring Boot 4.2.1 and targets Java 21. Use JDK 21 or 25. The Maven wrapper downloads build dependencies on the first run. Live requests need HTTPS access to HackerRank. No database or API key is required.

On GitHub, copy the URL under **Code → HTTPS**. Replace `REPOSITORY_URL` with that URL in the first command.

```bash
git clone "REPOSITORY_URL" author-history
cd author-history
chmod +x mvnw
./mvnw clean verify
./mvnw spring-boot:run
```

Leave the server running on port `8080`. Press **Ctrl+C** to stop it.

## Try the endpoint

In a second terminal, request an author's history.

```bash
curl -i 'http://localhost:8080/api/authors/history?author=olalonde'
```

The example shows a `200 OK` response with the bio omitted for privacy. The API returns the original bio, including any HTML. Live data can change.

```json
[
  "[bio omitted]",
  "Show HN: This up votes itself",
  "Guacamole – A clientless remote desktop gateway"
]
```

A username containing only spaces returns `400 Bad Request`.

```bash
curl -i 'http://localhost:8080/api/authors/history?author=%20%20'
```

## How the history is built

1. Trim the username and query `/article_users?username={name}`. Include the first nonblank `about` for an exact match. Fetch articles even when the profile or bio is missing.
2. Fetch `/articles?author={name}&page=1` once. Process its articles, then fetch the remaining pages in order using `total_pages`.
3. Use `title` unless it is null or blank, then try `story_title`. Skip articles with neither value. Keep the original text, order and duplicates.

Set `HACKERRANK_BASE_URL` to override the default API root, `https://jsonmock.hackerrank.com/api`.

## HTTP responses

| HTTP status | Meaning |
| --- | --- |
| `200` | The lookup succeeded. The response is `[]` if there is no bio and no usable title. |
| `400` | The required `author` parameter is missing, empty or whitespace only. |
| `502` | The upstream request failed, the data was invalid or the article page count changed. |
| `504` | The HTTP client encountered a socket timeout while connecting or reading. |

If any page fails, the request fails without returning a partial history.

## Run the unit test

```bash
./mvnw test
```

The JUnit test uses Mockito to simulate two article pages without calling HackerRank. It verifies bio selection, title fallback, skipped entries, duplicates and the exact result order. It also checks that the service requests the profile and each page once.

## Known limitations

- The service fetches pages sequentially. Each call has a 3-second connect timeout and an 8-second read timeout. There is no overall deadline.
- The service holds the entire response in memory with no limit on the number of titles.
- If articles move between pages without changing the page count, the result can miss or repeat a title.
