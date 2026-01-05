// vfronter/src/api/ai.ts
export interface StreamHandlers {
    onToken?: (text: string) => void;
    onMessageEnd?: (meta: any) => void;
    onWorkflow?: (evt: any) => void;
    onNode?: (evt: any) => void;
    onTTS?: (chunk: Uint8Array) => void;
    onTTSEnd?: () => void;
    onError?: (err: any) => void;
    onComplete?: () => void;
}

import { API_BASE_URL, getAuthHeaders } from '../utils/request';

function b64ToBytes(b64: string): Uint8Array {
    try {
        const bin = atob(b64);
        const out = new Uint8Array(bin.length);
        for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
        return out;
    } catch {
        return new Uint8Array(0);
    }
}

// 向后兼容：chatStream(query, handlers) 仍可用；建议新用法：chatStream(query, bot, handlers)
export function chatStream(
    query: string,
    botOrHandlers?: string | StreamHandlers,
    handlers: StreamHandlers = {}
) {
    let bot = 'QueryBot';
    if (typeof botOrHandlers === 'string') {
        bot = botOrHandlers;
    } else if (botOrHandlers && typeof botOrHandlers === 'object') {
        handlers = botOrHandlers;
    }

    const controller = new AbortController();
    const url = `${API_BASE_URL}/dify/chat/stream?query=${encodeURIComponent(query)}&bot=${encodeURIComponent(bot)}`;

    (async () => {
        let completed = false;
        const complete = () => {
            if (completed) return;
            completed = true;
            handlers.onComplete?.();
            if (!controller.signal.aborted) controller.abort();
        };

        try {
            const resp = await fetch(url, {
                method: 'POST',
                headers: {
                    Accept: 'text/event-stream',
                    'Cache-Control': 'no-cache',
                    ...getAuthHeaders(),
                },
                signal: controller.signal,
            });
            if (!resp.ok || !resp.body) throw new Error(`HTTP ${resp.status}`);

            const reader = resp.body.getReader();
            const decoder = new TextDecoder('utf-8');
            let buffer = '';

            while (true) {
                const { value, done } = await reader.read();
                if (done) { complete(); break; }

                buffer += decoder.decode(value, { stream: true }).replace(/\r\n/g, '\n');

                let idx;
                while ((idx = buffer.indexOf('\n\n')) !== -1) {
                    const rawEvent = buffer.slice(0, idx);
                    buffer = buffer.slice(idx + 2);

                    const lines = rawEvent.split('\n');
                    let dataPayload = '';
                    for (let line of lines) {
                        let trimmed = line.trimStart();
                        if (!trimmed.startsWith('data:')) continue;
                        trimmed = trimmed.slice(5).trimStart();
                        while (trimmed.startsWith('data:')) trimmed = trimmed.slice(5).trimStart();
                        dataPayload += trimmed + '\n';
                    }
                    if (!dataPayload) continue;

                    const payload = dataPayload.trimEnd();
                    if (payload === '[DONE]' || payload === 'DONE') { complete(); return; }

                    try {
                        const obj = JSON.parse(payload);
                        const evt = obj?.event as string | undefined;

                        switch (evt) {
                            case 'message': {
                                const text = typeof obj?.answer === 'string' ? obj.answer : '';
                                if (text) handlers.onToken?.(text);
                                break;
                            }
                            case 'message_end': {
                                handlers.onMessageEnd?.(obj?.metadata ?? obj);
                                break;
                            }
                            case 'workflow_started':
                            case 'workflow_finished': {
                                handlers.onWorkflow?.(obj);
                                break;
                            }
                            case 'node_started':
                            case 'node_finished': {
                                handlers.onNode?.(obj);
                                break;
                            }
                            case 'tts_message': {
                                const audioB64 = obj?.audio as string | undefined;
                                if (audioB64) {
                                    const bytes = b64ToBytes(audioB64);
                                    if (bytes.length) handlers.onTTS?.(bytes);
                                }
                                break;
                            }
                            case 'tts_message_end': {
                                handlers.onTTSEnd?.();
                                break;
                            }
                            default: {
                                const fallback =
                                    obj?.answer ??
                                    obj?.data?.answer ??
                                    obj?.data?.content ??
                                    obj?.output ??
                                    obj?.text;
                                if (typeof fallback === 'string') handlers.onToken?.(fallback);
                            }
                        }
                    } catch {
                        handlers.onToken?.(payload);
                    }
                }
            }
        } catch (err) {
            if ((err as any)?.name === 'AbortError') { complete(); return; }
            handlers.onError?.(err);
            complete();
        }
    })();

    return { cancel: () => controller.abort() };
}
