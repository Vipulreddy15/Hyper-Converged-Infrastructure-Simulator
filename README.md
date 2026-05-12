# HCI Cluster Simulator

This is the simplest way to use it:

```bash
cd backend
mvn spring-boot:run
```

Then open:

[http://localhost:8080](http://localhost:8080)

What you can do on the page:

- Click `Load Demo Cluster` to populate sample nodes and workloads.
- Add a node manually.
- Deploy a workload manually.
- Click `Fail This Node` on any active node.
- Refresh to see current cluster state.

Main API endpoints:

- `POST /nodes`
- `POST /deploy`
- `POST /fail-node`
- `GET /cluster-status`

Example requests:

```json
{ "id": "node-1", "totalCpu": 16, "totalRam": 64 }
```

```json
{ "id": "app-1", "cpuRequired": 2, "ramRequired": 8 }
```

```json
{ "nodeId": "node-1" }
```
