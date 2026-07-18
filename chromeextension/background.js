chrome.runtime.onInstalled.addListener(() => {

    chrome.contextMenus.create({
        id: "summarize",
        title: "Summarize using AI",
        contexts: ["selection"]
    });

    chrome.contextMenus.create({
        id: "suggest",
        title: "Suggest using AI",
        contexts: ["selection"]
    });

});

chrome.contextMenus.onClicked.addListener(async (info) => {

    try {

        const response = await fetch(
            "http://localhost:8080/api/research/process",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    content: info.selectionText,
                    operation: info.menuItemId
                })
            }
        );

        const result = await response.text();

        chrome.storage.local.set({
            operation: info.menuItemId,
            selectedText: info.selectionText,
            result: result
        });

    } catch (e) {

        chrome.storage.local.set({
            operation: info.menuItemId,
            selectedText: info.selectionText,
            result: "Error : " + e.message
        });

    }

});