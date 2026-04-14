function injectStyles() {
    if (document.getElementById("mailforge-ai-styles")) return;

    const style = document.createElement("style");
    style.id = "mailforge-ai-styles";
    style.textContent = `
        .mailForge-Ai {
            display: inline-flex !important;
            align-items: center;
            justify-content: center;
            gap: 8px;
            min-width: 110px;
            transition: opacity 0.2s ease, transform 0.1s ease;
        }

        .mailForge-Ai.loading {
            pointer-events: none;
            opacity: 0.85;
        }

        .mailForge-Ai .mailforge-spinner {
            width: 14px;
            height: 14px;
            border: 2px solid rgba(255, 255, 255, 0.45);
            border-top-color: #ffffff;
            border-radius: 50%;
            animation: mailforge-spin 0.8s linear infinite;
            display: none;
        }

        .mailForge-Ai.loading .mailforge-spinner {
            display: inline-block;
        }

        @keyframes mailforge-spin {
            from { transform: rotate(0deg); }
            to { transform: rotate(360deg); }
        }
    `;
    document.head.appendChild(style);
}


// Function to fetch the compose reply toolbar
function findComposeToolBar() {
    const selectors = ['.btC', '.aDh', '[role="toolbar"]', '.gU.Up'];

    for (const selector of selectors) {
        const toolbar = document.querySelector(selector);
        if (toolbar) {
            return toolbar;
        }
    }

    return null;
}

// Function to get the email content
function getEmailContent() {
    const selectors = ['.h7', '.a3s.aiL', '.gmail_quote', '[role="presentation"]'];

    for (const selector of selectors) {
        const content = document.querySelector(selector);
        if (content) {
            return content.innerText.trim();
        }
    }

    return null;
}

// Function to create AI reply button
function createButton() {
    const button = document.createElement("div");
    button.className = "T-I J-J5-Ji aoO v7 T-I-atl L3 mailForge-Ai";
    button.setAttribute("data-tooltip", "Generate Reply");
    button.setAttribute("role", "button");
    button.style.userSelect = "none";
    button.style.borderRadius = "20px";
    button.style.marginRight = "8px";
    button.style.padding = "0 14px";
    button.style.height = "36px";

    button.innerHTML = `
        <span class="mailforge-label">AI Reply</span>
        <span class="mailforge-spinner"></span>
    `;

    return button;
}
function setButtonLoading(button, isLoading) {
    const label = button.querySelector(".mailforge-label");

    if (isLoading) {
        button.classList.add("loading");
        button.setAttribute("aria-disabled", "true");
        if (label) label.textContent = "Generating...";
    } else {
        button.classList.remove("loading");
        button.setAttribute("aria-disabled", "false");
        if (label) label.textContent = "AI Reply";
    }
}

// Function to inject the AI reply button
function injectButton() {
    const existingButton = document.querySelector('.mailForge-Ai');
    if (existingButton) {
        existingButton.remove();
    }

    const composeBar = findComposeToolBar();
    if (!composeBar) {
        return;
    }

    const replyButton = createButton();

    replyButton.addEventListener("click", async () => {
        if (replyButton.classList.contains("loading")) return;

        const emailContent = getEmailContent();
        const tone = "professional";

        if (!emailContent) {
            alert("No email content found.");
            return;
        }

        try {
            setButtonLoading(replyButton, true);

            const response = await fetch("http://localhost:8080/generate-reply", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    email: emailContent,
                    tone: tone
                })
            });

            if (!response.ok) {
                throw new Error("API request failed");
            }

            const data = await response.json();
            const reply = data.response;
            insertReply(reply);

        } catch (err) {
            console.error("Error calling backend:", err);
            alert("Failed to generate reply. Check console for details.");
        } finally {
            setButtonLoading(replyButton, false);
        }
    });

    composeBar.insertBefore(replyButton, composeBar.firstChild);
}

// Updated insertReply function - insert plain text, not HTML
function insertReply(replyText) {
    console.log("Original replyText:", replyText);
    console.log("Type of replyText:", typeof replyText);

    const composeBoxSelectors = [
        '[role="textbox"][g_editable="true"]',
        '.Ar.Au',
        '.Am.Al.editable.LW-avf'
    ];

    let composeBox = null;
    for (const selector of composeBoxSelectors) {
        composeBox = document.querySelector(selector);
        if (composeBox) {
            console.log("Found compose box with selector:", selector);
            break;
        }
    }

    if (composeBox) {
        // Clean the text but keep actual newlines (don't convert to <br>)
        let cleanReply = replyText
            .replace(/\\n/g, '\n')
            .trim();

        console.log("Cleaned reply:", cleanReply);

        composeBox.focus();

        // Use insertText with plain text (no HTML)
        document.execCommand('insertText', false, cleanReply);

        console.log("Reply inserted successfully!");
        return true;
    }

    console.error("Compose box not found");
    return false;
}


// Initialize the extension
function initExtension() {
    injectStyles();
    injectButton();

    const observer = new MutationObserver((mutations) => {
        for (const mutation of mutations) {
            const addedNodes = Array.from(mutation.addedNodes);
            const hasComposeElements = addedNodes.some(node =>
                node.nodeType === Node.ELEMENT_NODE && (
                    node.matches('.aDh, .btC, [role="dialog"]') ||
                    node.querySelector('.aDh, .btC, [role="dialog"]')
                )
            );

            if (hasComposeElements) {
                injectButton();
            }
        }
    });

    observer.observe(document.body, {
        childList: true,
        subtree: true
    });

    console.log("Email Reply Extension initialized");
}

// Start the extension when DOM is fully loaded
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initExtension);
} else {
    initExtension();
}