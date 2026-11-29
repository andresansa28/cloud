FROM node:20-alpine

WORKDIR /app

# Copia i file delle dipendenze
COPY package*.json ./

# Installa i pacchetti
RUN npm install

# Copia il codice sorgente rimanente
COPY . .

# Esponi la porta del server di sviluppo
EXPOSE 5173

# Avvia Vite forzando l'ascolto su tutte le interfacce di rete
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]
