const url =
  "http://localhost:8083/api/v1/forms/8e48be64-1f98-43ab-bda1-b80c6f0c5f76/details";

for (let i = 0; i < 1; i++) {
  fetch(url, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
      Authorization:
        "Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI5NDI3ZjMxNy04YjJmLTQ5OTAtYmEyNS1iYTE5MjI5ODM2MTMiLCJlbWFpbCI6InNhaGFzb3VnYXRhNDU5QGdtYWlsLmNvbSIsIm5hbWUiOiJTb3VnYXRhIFNhaGEiLCJhdmF0YXJVcmwiOiJodHRwczovL2xoMy5nb29nbGV1c2VyY29udGVudC5jb20vYS9BQ2c4b2NJOXJkZHRrZzFEMFNlZVlMQkFQUThpSzE2VV9DdmdKV0lVYlRWQjhGU1ZiZXFxVUp5RD1zOTYtYyIsImlhdCI6MTc5NDE0NzgwNywiZXhwIjoxNzk3NzQ3ODA3fQ.w8UN-U7j_G2sVgWxqK9T6okbjgy9k9oagHYY37eXu1U",
    },
  }).then((res) => {
    res.json().then((body) => {
      console.log(body);
    });
  });
}
