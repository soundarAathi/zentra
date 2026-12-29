const toggle = document.querySelector(".menu-toggle");
const links = document.querySelector(".nav-links");

if (toggle && links) {
  toggle.addEventListener("click", () => {
    const isOpen = links.classList.toggle("open");
    toggle.setAttribute("aria-expanded", String(isOpen));
    toggle.textContent = isOpen ? "✕" : "☰";
  });
  links.querySelectorAll("a").forEach((link) => {
    link.addEventListener("click", () => {
      links.classList.remove("open");
      toggle.setAttribute("aria-expanded", "false");
      toggle.textContent = "☰";
    });
  });
}

const year = document.querySelector("#year");
if (year) year.textContent = new Date().getFullYear();

// Simple local demo chat: replies are predefined and no messages are stored.
const chatPanel = document.querySelector("#chat-panel");
const chatLauncher = document.querySelector("#chat-launcher");
const chatClose = document.querySelector("#chat-close");
const chatMessages = document.querySelector("#chat-messages");
const chatForm = document.querySelector("#chat-form");
const chatInput = document.querySelector("#chat-input");

function setChatOpen(open) {
  if (!chatPanel || !chatLauncher) return;
  chatPanel.hidden = !open;
  chatLauncher.setAttribute("aria-expanded", String(open));
  if (open) chatInput?.focus();
}

chatLauncher?.addEventListener("click", () => setChatOpen(chatPanel.hidden));
chatClose?.addEventListener("click", () => setChatOpen(false));
document.querySelectorAll("[data-open-chat]").forEach((link) => {
  link.addEventListener("click", (event) => {
    event.preventDefault();
    setChatOpen(true);
  });
});

function addChatBubble(message, type) {
  const bubble = document.createElement("div");
  bubble.className = "chat-bubble " + type;
  bubble.textContent = message;
  chatMessages?.appendChild(bubble);
  if (chatMessages) chatMessages.scrollTop = chatMessages.scrollHeight;
}

function getDemoReply(message) {
  const text = message.toLowerCase();
  if (/service|offer|help/.test(text)) return "Zentra specialises in Rest Assured API, Playwright JavaScript and Selenium Java automation framework development.";
  if (/test|qa|automation|playwright|selenium|api/.test(text)) return "We build Rest Assured API, Playwright JS and Selenium Java frameworks. Share your application type and automation goals.";
  if (/website|web|landing|design/.test(text)) return "Zentra focuses on test automation frameworks rather than website development. Tell us about your API or UI testing requirement.";
  if (/contact|email|phone|whatsapp|call/.test(text)) return "You can email soundararajan.2911@gmail.com or WhatsApp +91 81489 92911.";
  if (/price|cost|quote|budget/.test(text)) return "Pricing depends on the scope and timeline. Share your requirement and we can discuss an estimate.";
  if (/hello|hi|hey/.test(text)) return "Hello! Thanks for contacting Zentra. Are you looking for API automation or a UI automation framework?";
  return "Thanks for your message. This is a demo chat with predefined replies. For a real enquiry, email soundararajan.2911@gmail.com or WhatsApp +91 81489 92911.";
}

function sendChatMessage(message) {
  const clean = message.trim();
  if (!clean) return;
  addChatBubble(clean, "user");
  addChatBubble(getDemoReply(clean), "bot");
}

chatForm?.addEventListener("submit", (event) => {
  event.preventDefault();
  sendChatMessage(chatInput?.value || "");
  if (chatInput) chatInput.value = "";
});

chatMessages?.addEventListener("click", (event) => {
  const choice = event.target.closest("[data-chat-choice]");
  if (!choice) return;
  const prompts = {
    services: "What services do you offer?",
    testing: "I need testing support",
    website: "I need an automation framework",
    contact: "How can I contact you?"
  };
  sendChatMessage(prompts[choice.dataset.chatChoice] || "");
  choice.parentElement?.remove();
});

const enquiryForm = document.querySelector("#enquiry-form-fields");
enquiryForm?.addEventListener("submit", (event) => {
  event.preventDefault();
  const data = new FormData(enquiryForm);
  const message = ["Hello Zentra Technologies, I'd like to enquire about your services.", "Name: " + data.get("name"), "Email: " + data.get("email"), "Service: " + data.get("service"), "Requirement: " + data.get("details")].join("\n");
  window.open("https://wa.me/918148992911?text=" + encodeURIComponent(message), "_blank", "noopener,noreferrer");
});
