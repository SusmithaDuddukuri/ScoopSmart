export async function api(path, body) {
  const options = body && {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  };
  const response = await fetch(`/api/${path}`, options);
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    const message = data.message || `Request failed (${response.status}).`;
    throw Object.assign(new Error(message), { status: response.status });
  }
  return data;
}
