const nodeForm = document.getElementById("nodeForm");
const workloadForm = document.getElementById("workloadForm");
const refreshButton = document.getElementById("refreshStatus");
const loadDemoButton = document.getElementById("loadDemo");
const statusOutput = document.getElementById("statusOutput");
const nodesGrid = document.getElementById("nodesGrid");
const message = document.getElementById("message");

const totalNodes = document.getElementById("totalNodes");
const activeNodes = document.getElementById("activeNodes");
const cpuUsage = document.getElementById("cpuUsage");
const ramUsage = document.getElementById("ramUsage");

nodeForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    await postJson("/nodes", {
        id: document.getElementById("nodeId").value.trim(),
        totalCpu: Number(document.getElementById("nodeCpu").value),
        totalRam: Number(document.getElementById("nodeRam").value)
    });

    nodeForm.reset();
    await loadClusterStatus();
});

workloadForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    await postJson("/deploy", {
        id: document.getElementById("workloadId").value.trim(),
        cpuRequired: Number(document.getElementById("workloadCpu").value),
        ramRequired: Number(document.getElementById("workloadRam").value)
    });

    workloadForm.reset();
    await loadClusterStatus();
});

refreshButton.addEventListener("click", loadClusterStatus);
loadDemoButton.addEventListener("click", loadDemoCluster);

async function postJson(path, payload) {
    try {
        const response = await fetch(path, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Request failed");
        }

        showMessage(data.message || "Success");
        return data;
    } catch (error) {
        showMessage(error.message, true);
        return null;
    }
}

async function loadClusterStatus() {
    try {
        const response = await fetch("/cluster-status");
        const data = await response.json();

        updateSummary(data.summary || {});
        statusOutput.textContent = JSON.stringify(data.summary || {}, null, 2);
        renderNodes(data.nodes || []);
    } catch (error) {
        showMessage(`Could not load cluster status: ${error.message}`, true);
    }
}

function updateSummary(summary) {
    totalNodes.textContent = summary.totalNodes ?? 0;
    activeNodes.textContent = summary.activeNodes ?? 0;
    cpuUsage.textContent = `${summary.usedCpu ?? 0} / ${summary.totalCpu ?? 0}`;
    ramUsage.textContent = `${summary.usedRam ?? 0} / ${summary.totalRam ?? 0}`;
}

function renderNodes(nodes) {
    nodesGrid.innerHTML = "";

    if (nodes.length === 0) {
        nodesGrid.innerHTML = "<p>No nodes yet. Click \"Load Demo Cluster\" or add one manually.</p>";
        return;
    }

    for (const node of nodes) {
        const card = document.createElement("article");
        card.className = `node-card ${node.active ? "" : "failed"}`;

        const workloads = (node.workloads || []).join(", ") || "None";
        const failButton = node.active
            ? `<button class="danger" data-node-id="${node.id}">Fail This Node</button>`
            : "";

        card.innerHTML = `
            <h3>${node.id}</h3>
            <p><strong>Status:</strong> ${node.active ? "ACTIVE" : "FAILED"}</p>
            <p><strong>CPU:</strong> ${node.usedCpu} / ${node.totalCpu}</p>
            <p><strong>RAM:</strong> ${node.usedRam} / ${node.totalRam}</p>
            <p><strong>Workloads:</strong> ${workloads}</p>
            ${failButton}
        `;

        nodesGrid.appendChild(card);
    }

    document.querySelectorAll("[data-node-id]").forEach((button) => {
        button.addEventListener("click", async () => {
            await postJson("/fail-node", { nodeId: button.dataset.nodeId });
            await loadClusterStatus();
        });
    });
}

async function loadDemoCluster() {
    const requests = [
        ["/nodes", { id: "node-1", totalCpu: 16, totalRam: 64 }],
        ["/nodes", { id: "node-2", totalCpu: 16, totalRam: 64 }],
        ["/nodes", { id: "node-3", totalCpu: 8, totalRam: 32 }],
        ["/deploy", { id: "app-1", cpuRequired: 2, ramRequired: 8 }],
        ["/deploy", { id: "app-2", cpuRequired: 4, ramRequired: 16 }],
        ["/deploy", { id: "app-3", cpuRequired: 1, ramRequired: 4 }]
    ];

    let succeeded = 0;
    for (const [path, payload] of requests) {
        const result = await postJson(path, payload);
        if (result) {
            succeeded += 1;
        }
    }

    if (succeeded > 0) {
        showMessage("Demo cluster loaded.");
    }

    await loadClusterStatus();
}

function showMessage(text, isError = false) {
    message.textContent = text;
    message.style.color = isError ? "#b2472e" : "#1f6f5f";
}

loadClusterStatus();
