import { vi } from "vitest";

export type Reply = unknown;

export const errorResponse = (status = 500) => new Response("{}", { status });

const toResponse = (reply: Reply) =>
  reply instanceof Response
    ? reply
    : new Response(JSON.stringify(reply), {
        status: 200,
        headers: { "Content-Type": "application/json" },
      });

export const stubFetch = (routes: Record<string, Reply[]>) => {
  const queues = new Map(Object.entries(routes).map(([path, replies]) => [path, [...replies]]));
  const fetchMock = vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
    const path = String(input);
    const key = `${init?.method ?? "GET"} ${path}`;
    const queue = queues.get(key) ?? (init?.method ? undefined : queues.get(path));
    if (!queue) throw new Error(`Unexpected request ${key}`);
    const reply = queue.length > 1 ? queue.shift() : queue[0];
    if (reply instanceof Error) throw reply;
    return toResponse(await reply);
  });
  vi.stubGlobal("fetch", fetchMock);
  return fetchMock;
};

export const requestedPaths = (fetchMock: ReturnType<typeof stubFetch>) =>
  fetchMock.mock.calls.map(([input]) => String(input));

export const recordedRequests = (fetchMock: ReturnType<typeof stubFetch>) =>
  fetchMock.mock.calls.map(([input, init]) => ({
    method: init?.method ?? "GET",
    url: String(input),
    body: init?.body === undefined ? undefined : JSON.parse(String(init.body)),
  }));
