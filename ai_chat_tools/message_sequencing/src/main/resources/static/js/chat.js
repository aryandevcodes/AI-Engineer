
const form = document.querySelector("#chat-form");
const input = document.querySelector("#message-input");
const sendButton = document.querySelector("#send-button");
const stopButton = document.querySelector("#stop-button");
const welcome = document.querySelector("#welcome");
const messageList = document.querySelector("#message-list");
const conversation = document.querySelector(".conversation");

let isBusy = false;
let activeController = null;

/* ---------- conversation state ---------- */
const conversationId = crypto.randomUUID();
const history = [];
const MAX_HISTORY = 12;

/* ---------- markdown ---------- */
if (window.marked) {
    marked.setOptions({
        breaks: true,
        gfm: true,
        highlight: (code, lang) => {
            try {
                if (lang && window.hljs && hljs.getLanguage(lang)) {
                    return hljs.highlight(code, { language: lang }).value;
                }
                return window.hljs ? hljs.highlightAuto(code).value : code;
            } catch {
                return code;
            }
        }
    });
}

function renderMarkdown(text) {
    if (!window.marked) return escapeHtml(text);

    const html = marked.parse(text);

    return window.DOMPurify
        ? DOMPurify.sanitize(html, {
            ADD_ATTR: ["target", "rel"],
            FORBID_TAGS: ["style", "script", "iframe"]
        })
        : html;
}

function escapeHtml(text) {
    const div = document.createElement("div");
    div.textContent = text;
    return div.innerHTML;
}

/* ---------- helpers ---------- */
function scrollToLatest() {
    conversation.scrollTo({
        top: conversation.scrollHeight,
        behavior: "auto"
    });
}

function createMessage(role, text = "") {
    const message = document.createElement("article");
    message.className = `message ${role}`;

    const avatar = document.createElement("div");
    avatar.className = "message-avatar";
    avatar.setAttribute("aria-hidden", "true");
    avatar.textContent = role === "user" ? "Y" : "✦";

    const content = document.createElement("div");
    content.className = "message-content";

    const label = document.createElement("div");
    label.className = "message-label";
    label.textContent = role === "user" ? "You" : "Mirth";

    const body = document.createElement("div");
    body.className = "message-text";

    if (role === "assistant") body.classList.add("md");

    body.textContent = text;

    content.append(label, body);
    message.append(avatar, content);
    messageList.append(message);

    return { message, body };
}

function setBusy(busy) {
    isBusy = busy;
    sendButton.disabled = busy || !input.value.trim();
    sendButton.classList.toggle("loading", busy);
    input.disabled = busy;
    stopButton.hidden = !busy;

    sendButton.setAttribute(
        "aria-label",
        busy ? "Mirth is responding" : "Send message"
    );
}

/* ---------- streaming (SSE) ---------- */

async function streamReply(request, target) {
    activeController = new AbortController();
    const controller = activeController;

    const response = await fetch("/api/chat", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Accept": "text/event-stream"
        },
        body: JSON.stringify(request),
        signal: controller.signal
    });

    if (!response.ok) {
        throw new Error(`The chat service returned ${response.status}.`);
    }

    if (!response.body) {
        throw new Error("Streaming is not supported by this browser.");
    }

    const reader = response.body.getReader();
    const decoder = new TextDecoder();

    let fullText = "";
    let eventBuffer = "";
    let receivedContent = false;
    let streamFinished = false;

    const tokenQueue = [];

    const DISPLAY_INTERVAL = 30;

    const typing = target.querySelector(".typing-indicator");
    if (typing) typing.remove();

    target.classList.add("streaming");

    function paint() {
        target.innerHTML = renderMarkdown(fullText);

        target.querySelectorAll("a").forEach(a => {
            a.target = "_blank";
            a.rel = "noopener noreferrer";
        });

        scrollToLatest();
    }

    // Extract content from an SSE event
    function processEvent(event) {
        if (!event.trim()) return;

        const dataLines = event
            .split(/\r?\n/)
            .filter(line => line.startsWith("data:"))
            .map(line => line.slice(5).replace(/^ /, ""));

        if (!dataLines.length) return;

        const data = dataLines.join("\n");

        if (data) {
            tokenQueue.push(data);
            receivedContent = true;
        }
    }

    // Continuously display queued content while reading the stream
    async function displayTokens() {
        while (!streamFinished || tokenQueue.length > 0) {
            if (tokenQueue.length > 0) {
                const token = tokenQueue.shift();

                fullText += token;
                paint();

                await new Promise(resolve =>
                    setTimeout(resolve, DISPLAY_INTERVAL)
                );
            } else {
                await new Promise(resolve => setTimeout(resolve, 10));
            }
        }
    }

    // Start displaying independently of the network reader
    const displayPromise = displayTokens();

    try {
        while (true) {
            const { value, done } = await reader.read();

            if (done) {
                eventBuffer += decoder.decode();

                if (eventBuffer.trim()) {
                    processEvent(eventBuffer);
                }

                break;
            }

            eventBuffer += decoder.decode(value, { stream: true });

            const events = eventBuffer.split(/\r?\n\r?\n/);
            eventBuffer = events.pop() || "";

            for (const event of events) {
                processEvent(event);
            }
        }
    } finally {
        streamFinished = true;

        // Wait for queued content to finish displaying.
        await displayPromise;

        target.classList.remove("streaming");

        if (activeController === controller) {
            activeController = null;
        }

        reader.releaseLock();
    }

    if (!receivedContent) {
        throw new Error("Mirth didn't send a reply. Please try again.");
    }

    return fullText;
}


/* ---------- send ---------- */
async function sendMessage(rawMessage) {
    const prompt = rawMessage.trim();

    if (!prompt || isBusy) return;

    welcome.hidden = true;

    createMessage("user", prompt);

    const reply = createMessage("assistant");

    const typing = document.createElement("div");
    typing.className = "typing-indicator";
    typing.setAttribute("aria-label", "Mirth is thinking");
    typing.innerHTML = "<span></span><span></span><span></span>";

    reply.body.append(typing);

    input.value = "";
    input.style.height = "auto";

    setBusy(true);
    scrollToLatest();

    const request = {
        conversationId,
        message: prompt,
        history: history.slice(-MAX_HISTORY),
        mode: "chat"
    };

    try {
        const fullReply = await streamReply(request, reply.body);

        history.push({ role: "user", content: prompt });
        history.push({ role: "assistant", content: fullReply });

    } catch (error) {
        reply.body.querySelector(".typing-indicator")?.remove();
        reply.body.classList.remove("streaming");

        if (error && error.name === "AbortError") {
            reply.message.classList.add("aborted");

            if (!reply.body.textContent.trim()) {
                reply.body.textContent = "Stopped.";
            }
        } else {
            reply.message.classList.add("error");

            reply.body.textContent =
                error instanceof Error
                    ? error.message
                    : "Something went wrong. Please try again.";
        }

    } finally {
        setBusy(false);
        input.focus();
        scrollToLatest();
    }
}

/* ---------- events ---------- */
form.addEventListener("submit", (event) => {
    event.preventDefault();
    sendMessage(input.value);
});

stopButton.addEventListener("click", () => {
    if (activeController) {
        activeController.abort();
    }
});

input.addEventListener("input", () => {
    input.style.height = "auto";

    input.style.height =
        `${Math.min(input.scrollHeight, 140)}px`;

    sendButton.disabled = !input.value.trim() || input.disabled;
});

input.addEventListener("keydown", (event) => {
    if (event.key === "Enter" && !event.shiftKey) {
        event.preventDefault();
        form.requestSubmit();
    }
});

document.querySelectorAll(".suggestion").forEach((suggestion) => {
    suggestion.addEventListener("click", () => {
        sendMessage(suggestion.dataset.prompt || "");
    });
});
