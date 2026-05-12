const API_BASE = 'http://localhost:8080';

const nodeForm = document.getElementById('nodeForm');
const workloadForm = document.getElementById('workloadForm');
const failureForm = document.getElementById('failureForm');
const refreshBtn = document.getElementById('refreshStatus');
const statusOutput = document.getElementById('statusOutput');
const nodesGrid = document.getElementById('nodesGrid');
const message = document.getElementById('message');

nodeForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    await apiCall('/nodes', {
        id: document.getElementById('nodeId').value,
        totalCpu: Number(document.getElementById('nodeCpu').value),
        totalRam: Number(document.getElementById('nodeRam').value)
    });
    nodeForm.reset();
    await loadClusterStatus();
});

workloadForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    await apiCall('/deploy', {
        id: document.getElementById('workloadId').value,
        cpuRequired: Number(document.getElementById('workloadCpu').value),
        ramRequired: Number(document.getElementById('workloadRam').value)
    });
    workloadForm.reset();
    await loadClusterStatus();
});

failureForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    await apiCall('/fail-node', {
        nodeId: document.getElementById('failureNodeId').value
    });
    failureForm.reset();
    await loadClusterStatus();
});

refreshBtn.addEventListener('click', loadClusterStatus);

async function apiCall(path, payload) {
    try {
        const response = await fetch(`${API_BASE}${path}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.message || 'Request failed');
        }

        showMessage(data.message || 'Success', false);
        return data;
    } catch (err) {
        showMessage(err.message, true);
    }
}

async function loadClusterStatus() {
    try {
        const response = await fetch(`${API_BASE}/cluster-status`);
        const data = await response.json();
        statusOutput.textContent = JSON.stringify(data.summary, null, 2);
        renderNodes(data.nodes || []);
    } catch (err) {
        showMessage(`Failed to load cluster status: ${err.message}`, true);
    }
}

function renderNodes(nodes) {
    nodesGrid.innerHTML = '';

    if (nodes.length === 0) {
        nodesGrid.innerHTML = '<p>No nodes available.</p>';
        return;
    }

    for (const node of nodes) {
        const card = document.createElement('div');
        card.className = `node-card ${node.active ? '' : 'failed'}`;
        card.innerHTML = `
            <strong>${node.id}</strong><br>
            State: ${node.active ? 'ACTIVE' : 'FAILED'}<br>
            CPU: ${node.usedCpu}/${node.totalCpu}<br>
            RAM: ${node.usedRam}/${node.totalRam}<br>
            Workloads: ${(node.workloads || []).join(', ') || 'None'}
        `;
        nodesGrid.appendChild(card);
    }
}

function showMessage(text, isError) {
    message.textContent = text;
    message.style.color = isError ? '#b42318' : '#0b6b1a';
}

loadClusterStatus();
