const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

const AUTH_TOKEN_KEY = "authToken";

function getAuthToken(): string | null {
  if (typeof window === "undefined") {
    return null;
  }
  return window.localStorage.getItem(AUTH_TOKEN_KEY);
}

export const customFetch = async <T>(
  url: string,
  options: RequestInit,
): Promise<T> => {
  const token = getAuthToken();
  const headers = new Headers(options.headers);
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  const res = await fetch(`${API_BASE_URL}${url}`, { ...options, headers });
  const body = [204, 205, 304].includes(res.status) ? null : await res.text();

  let data: unknown = undefined;
  if (body) {
    const contentType = res.headers.get("content-type");
    if (contentType?.includes("application/json")) {
      try {
        data = JSON.parse(body);
      } catch {
        data = undefined;
      }
    }
  }

  // レスポンス型は operationId ごとにステータスコードで判別されるユニオン型
  // (例: registerResponse = registerResponse201 | registerResponse409) になっているため、
  // ここでは throw せず status を含めてそのまま返し、呼び出し側で判別させる。
  return { data, status: res.status, headers: res.headers } as T;
};

export default customFetch;
