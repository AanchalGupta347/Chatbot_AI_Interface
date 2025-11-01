class CompanyChatbot {
    constructor() {
        this.companyUrl = localStorage.getItem('companyUrl');
        this.chatMessages = document.getElementById('chatMessages');
        this.messageInput = document.getElementById('messageInput');
        this.chatForm = document.getElementById('chatForm');
        this.sendBtn = document.getElementById('sendBtn');

        this.init();
    }

    init() {
        if (!this.companyUrl) {
            window.location.href = '/';
            return;
        }

        this.updateCompanyInfo();
        this.bindEvents();
        this.sendInitialMessage();
    }

    updateCompanyInfo() {
        document.getElementById('companyUrl').textContent = this.companyUrl;
        const domain = this.companyUrl.replace(/https?:\/\/(www\.)?/, '').split('/')[0];
        document.getElementById('companyName').textContent = `Chat about ${domain}`;
    }

    bindEvents() {
        this.chatForm.addEventListener('submit', (e) => this.handleSubmit(e));
        this.messageInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                this.handleSubmit(e);
            }
        });
    }

    async sendInitialMessage() {
        // Send initial message to get company overview
        await this.sendMessage("Tell me about this company");
    }

    async handleSubmit(e) {
        e.preventDefault();
        const message = this.messageInput.value.trim();
        if (!message) return;

        this.addUserMessage(message);
        this.messageInput.value = '';
        this.setLoading(true);

        try {
            await this.sendMessage(message);
        } catch (error) {
            this.addBotMessage("Sorry, I encountered an error. Please try again.");
        }

        this.setLoading(false);
    }

    async sendMessage(message) {
        try {
            const response = await fetch('http://localhost:8081/api/chat/message', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    message: message,
                    companyUrl: this.companyUrl
                })
            });

            const data = await response.json();

            if (data.success) {
                this.addBotMessage(data.response);
            } else {
                this.addBotMessage(data.error || "Sorry, something went wrong.");
            }
        } catch (error) {
            console.error('Error:', error);
            this.addBotMessage("Sorry, I couldn't process your request. Please try again.");
        }
    }

    addUserMessage(message) {
        const messageDiv = this.createMessageElement('user', message, '👤');
        this.chatMessages.appendChild(messageDiv);
        this.scrollToBottom();
    }

    addBotMessage(message) {
        const messageDiv = this.createMessageElement('bot', message, '🤖');
        this.chatMessages.appendChild(messageDiv);
        this.scrollToBottom();
    }

    createMessageElement(type, content, avatar) {
        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${type}-message`;

        messageDiv.innerHTML = `
            <div class="message-avatar">${avatar}</div>
            <div class="message-content">
                <p>${this.formatMessage(content)}</p>
            </div>
        `;

        return messageDiv;
    }

    formatMessage(message) {
        // Convert line breaks to HTML
        return message.replace(/\n/g, '<br>');
    }

    setLoading(loading) {
        this.sendBtn.disabled = loading;
        this.messageInput.disabled = loading;

        if (loading) {
            this.sendBtn.innerHTML = '⏳ Sending...';
            this.showTypingIndicator();
        } else {
            this.sendBtn.innerHTML = 'Send 📤';
            this.hideTypingIndicator();
        }
    }

    showTypingIndicator() {
        const existingIndicator = document.querySelector('.typing-indicator');
        if (existingIndicator) return;

        const typingDiv = document.createElement('div');
        typingDiv.className = 'message bot-message typing-indicator';
        typingDiv.style.display = 'flex';

        typingDiv.innerHTML = `
            <div class="message-avatar">🤖</div>
            <div class="message-content">
                <div class="typing-dots">
                    <div class="typing-dot"></div>
                    <div class="typing-dot"></div>
                    <div class="typing-dot"></div>
                </div>
            </div>
        `;

        this.chatMessages.appendChild(typingDiv);
        this.scrollToBottom();
    }

    hideTypingIndicator() {
        const typingIndicator = document.querySelector('.typing-indicator');
        if (typingIndicator) {
            typingIndicator.remove();
        }
    }

    scrollToBottom() {
        this.chatMessages.scrollTop = this.chatMessages.scrollHeight;
    }
}

// Initialize chatbot when page loads
document.addEventListener('DOMContentLoaded', () => {
    if (document.getElementById('chatMessages')) {
        new CompanyChatbot();
    }
});




