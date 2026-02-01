function sendSelection() {
    const text = window.getSelection().toString().trim();
    if (text.length > 0) {
        chrome.storage.local.set({ selectedText: text });
        chrome.runtime.sendMessage({
            type: 'UPDATE_TEXT',
            text: text
        }).catch(err => {
            
        });
    }
}

document.addEventListener('mouseup', sendSelection);
document.addEventListener('keyup', sendSelection);
