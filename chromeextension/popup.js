document.addEventListener("DOMContentLoaded", () => {

    chrome.storage.local.get(
        ["operation", "selectedText", "result"],
        (data) => {

            document.getElementById("operation").textContent =
                data.operation || "";

            document.getElementById("selectedText").value =
                data.selectedText || "";

            document.getElementById("result").value =
                data.result || "";

        }
    );

    document.getElementById("copyBtn")
        .addEventListener("click", () => {

            const text =
                document.getElementById("result").value;

            navigator.clipboard.writeText(text);

            const btn =
                document.getElementById("copyBtn");

            btn.innerText = "Copied ✔";

            setTimeout(() => {

                btn.innerText = "Copy";

            },1500);

        });

});