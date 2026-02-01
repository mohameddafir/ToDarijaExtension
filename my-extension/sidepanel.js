document.addEventListener('DOMContentLoaded', () => {
    const inputText = document.getElementById('input-text');
    const translateBtn = document.getElementById('translate-btn');
    const outputText = document.getElementById('output-text');

   
    chrome.storage.local.get(['selectedText'], (result) => {
        if (result.selectedText) {
            inputText.value = result.selectedText;
        }
    });

    chrome.storage.onChanged.addListener((changes, namespace) => {
        if (namespace === 'local' && changes.selectedText) {
            inputText.value = changes.selectedText.newValue;
        }
    });

    chrome.runtime.onMessage.addListener((request, sender, sendResponse) => {
        if (request.type === 'UPDATE_TEXT') {
            inputText.value = request.text;
        }
    });

    translateBtn.addEventListener('click', async () => {
        const text = inputText.value;
        if (!text) return;

        outputText.value = "Translating...";

        try {
            const response = await fetch('http://localhost/my-extension/translate.php', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ text: text })
            });

            if (!response.ok) {
                throw new Error('Network response was not ok');
            }

            const translatedText = await response.text();
            outputText.value = translatedText;
        } catch (error) {
            console.error('Translation error:', error);
            outputText.value = "Error: " + error.message;
        }
    });
});
