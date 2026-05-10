const API_BASE = "/api";

class SmartParking {
    constructor() {
        this.slots = [];
        this.totalRevenue = 0;
        this.logs = [];
        this.currentReceipt = null;
        this.isConnected = false;
        this.init();
    }

    async init() {
        this.renderSlots();
        await this.syncWithBackend();
        document.getElementById('parkForm').addEventListener('submit', (e) => this.handlePark(e));
        document.getElementById('searchInput').addEventListener('input', (e) => this.handleSearch(e));
        document.getElementById('downloadBtn').addEventListener('click', () => this.downloadTicket());
        setInterval(() => this.syncWithBackend(), 2000);
    }

    async syncWithBackend() {
        try {
            const resp = await fetch(`${API_BASE}/status`);
            if (!resp.ok) throw new Error("Server error");
            const data = await resp.json();
            this.slots = data.slots;
            this.totalRevenue = data.revenue;
            this.isConnected = true;
            document.getElementById('totalRevenue').innerText = `₹${this.totalRevenue.toFixed(2)}`;
            this.renderSlots(document.getElementById('searchInput').value);
        } catch (e) {
            this.isConnected = false;
            this.renderError();
        }
    }

    renderSlots(filter = "") {
        const grid = document.getElementById('slotGrid');
        if (!this.isConnected && this.slots.length === 0) {
            grid.innerHTML = '<p style="grid-column: 1/-1; text-align: center; color: #ef4444; padding: 2rem;">Connecting to Java Server...</p>';
            return;
        }
        grid.innerHTML = '';
        this.slots.forEach(slot => {
            const plateMatch = filter === "" || (slot.occupied && slot.plate.toLowerCase().includes(filter.toLowerCase()));
            if (plateMatch) {
                const div = document.createElement('div');
                div.className = `slot ${slot.occupied ? 'occupied' : 'available'}`;
                div.innerHTML = `
                    <span class="id">Slot ${slot.id}</span>
                    <span class="type-icon">${this.getIcon(slot.type)}</span>
                    <span class="plate">${slot.occupied ? slot.plate : slot.type}</span>
                `;
                if (slot.occupied) {
                    div.title = "Click to Unpark";
                    div.onclick = () => this.handleUnpark(slot.id, slot.plate);
                }
                grid.appendChild(div);
            }
        });
    }

    renderError() {
        if (this.slots.length === 0) {
            document.getElementById('slotGrid').innerHTML = '<p style="grid-column: 1/-1; text-align: center; color: #ef4444; padding: 2rem;">⚠️ Java Backend Not Reachable</p>';
        }
    }

    getIcon(type) {
        return type === 'CAR' ? '🚗' : type === 'BIKE' ? '🏍️' : '🚛';
    }

    handleSearch(e) {
        this.renderSlots(e.target.value);
    }

    async handlePark(e) {
        e.preventDefault();
        const type = document.getElementById('vehicleType').value;
        const plate = document.getElementById('licensePlate').value;
        try {
            const resp = await fetch(`${API_BASE}/park`, {
                method: 'POST',
                body: `type=${type}&plate=${plate}`
            });
            const data = await resp.json();
            if (data.success) {
                alert(`Vehicle Parked!`);
                await this.syncWithBackend();
                e.target.reset();
            } else {
                alert(data.message);
            }
        } catch (e) {
            alert("Connection error.");
        }
    }

    async handleUnpark(slotId, plate) {
        if (!confirm(`Are you sure you want to unpark vehicle ${plate} from Slot ${slotId}?`)) {
            return;
        }

        try {
            const resp = await fetch(`${API_BASE}/unpark`, {
                method: 'POST',
                body: `slotID=${slotId}`
            });
            const data = await resp.json();
            if (data.success) {
                this.currentReceipt = {
                    id: data.ticketID,
                    plate: data.plate,
                    fee: data.fee,
                    exit: new Date().toLocaleString()
                };
                this.showReceipt(this.currentReceipt);
                this.logs.unshift(this.currentReceipt);
                await this.syncWithBackend();
                this.renderLogs();
            } else {
                alert(data.message);
            }
        } catch (e) {
            alert("Connection error.");
        }
    }

    showReceipt(log) {
        const content = document.getElementById('receiptContent');
        content.innerHTML = `
            <div class="receipt-row"><span>Ticket ID</span><span>${log.id}</span></div>
            <div class="receipt-row"><span>Vehicle</span><span>${log.plate}</span></div>
            <div class="fee-total">₹${log.fee}.00</div>
        `;
        document.getElementById('overlay').style.display = 'flex';
    }

    renderLogs() {
        const logList = document.getElementById('logList');
        logList.innerHTML = this.logs.map(log => `
            <div class="log-item"><div class="header"><span class="plate">${log.plate}</span><span class="fee">₹${log.fee}</span></div></div>
        `).join('');
    }

    downloadTicket() {
        if (!this.currentReceipt) return;
        const log = this.currentReceipt;
        const content = `RECEIPT: ${log.plate} - TICKET: ${log.id} - FEE: ₹${log.fee}`;
        const blob = new Blob([content], { type: 'text/plain' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a'); a.href = url; a.download = `ticket_${log.id}.txt`;
        a.click();
    }
}

const app = new SmartParking();

function closeReceipt() {
    document.getElementById('overlay').style.display = 'none';
}
