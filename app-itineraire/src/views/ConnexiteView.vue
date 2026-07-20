<template>
  <div class="dashboard">
    <header class="dashboard-header">
      <h1>Connexité du réseau</h1>
    </header>

    <div class="dashboard-body">
      <!-- Panneau de configuration -->
      <section class="panel panel-config" aria-label="Configuration de l'exploration">
        <div class="panel-block">
          <label for="recherche-station" class="field-label">Station de départ</label>

          <input
            id="recherche-station"
            v-model="recherche"
            type="text"
            class="input-recherche"
            placeholder="Rechercher une station…"
            :disabled="store.isConnexiteLoading"
          />

          <select
            v-model="stationChoisie"
            class="select-station"
            :disabled="store.isConnexiteLoading"
            :size="stationsFiltrees.length > 1 ? 6 : undefined"
          >
            <option value="" disabled>
              {{ stationsFiltrees.length }} station(s) disponible(s)
            </option>
            <option v-for="station in stationsFiltrees" :key="station" :value="station">
              {{ station }}
            </option>
          </select>
        </div>

        <div class="panel-block boutons-actions">
          <button
            class="btn btn-bfs"
            :disabled="!peutLancer"
            @click="lancerExploration('bfs')"
          >
            <span class="btn-icon">◆</span>
            Parcours en largeur (BFS)
          </button>
          <button
            class="btn btn-dfs"
            :disabled="!peutLancer"
            @click="lancerExploration('dfs')"
          >
            <span class="btn-icon">◆</span>
            Parcours en profondeur (DFS)
          </button>
        </div>

        <p v-if="store.erreurMessage" class="message-erreur" role="alert">
          <strong>Erreur —</strong> {{ store.erreurMessage }}
        </p>
      </section>

      <!-- Zone de résultats -->
      <section class="panel panel-resultats" aria-label="Résultats de l'exploration">
        <!-- État : chargement -->
        <div v-if="store.isConnexiteLoading" class="etat etat-chargement">
          <div class="spinner" aria-hidden="true"></div>
          <p>Calcul du parcours en cours…</p>
        </div>

        <!-- État : erreur bloquante sans résultat précédent -->
        <div
          v-else-if="store.erreurMessage && !store.ordreVisite"
          class="etat etat-vide"
        >
          <p class="etat-titre">Aucun résultat à afficher</p>
          <p class="etat-texte">Corrigez l'erreur ci-contre puis relancez une exploration.</p>
        </div>

        <!-- État : résultats disponibles -->
        <template v-else-if="store.ordreVisite && store.ordreVisite.length">
          <div class="resultats-header">
            <div>
              <span class="badge" :class="`badge-${store.typeParcours}`">
                {{ store.typeParcours?.toUpperCase() }}
              </span>
              <h2>Depuis {{ dernierDepart }}</h2>
            </div>
            <div class="stat-compteur">
              <span class="stat-valeur">{{ store.ordreVisite.length }}</span>
              <span class="stat-label">station(s) atteinte(s)</span>
            </div>
          </div>

          <div class="resultats-scroll">
            <AlgorithmTimeline
              :items="store.ordreVisite"
              :algo-type="store.typeParcours"
            />
          </div>
        </template>

        <!-- État : vide initial -->
        <div v-else class="etat etat-vide">
          <p class="etat-titre">Prêt à explorer</p>
          <p class="etat-texte">
            Choisissez une station de départ, puis lancez un BFS ou un DFS pour visualiser
            l'ordre de visite du réseau.
          </p>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useTransportStore } from '../stores/transportStore'
import AlgorithmTimeline from './AlgorithmTimeline.vue'

const store = useTransportStore()

const stationChoisie = ref('')
const recherche = ref('')
const dernierDepart = ref('')

const stationsFiltrees = computed(() => {
  const terme = recherche.value.trim().toLowerCase()
  if (!terme) return store.stationsDisponibles
  return store.stationsDisponibles.filter((station) =>
    station.toLowerCase().includes(terme)
  )
})

const peutLancer = computed(
  () => Boolean(stationChoisie.value) && !store.isConnexiteLoading
)

onMounted(() => {
  if (store.stationsDisponibles.length === 0) {
    store.chargerStations()
  }
})

const lancerExploration = (type) => {
  dernierDepart.value = stationChoisie.value
  store.lancerParcours(type, stationChoisie.value)
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Barlow+Condensed:wght@600;700&family=IBM+Plex+Sans:wght@400;500;600&family=IBM+Plex+Mono:wght@500;600&display=swap');

.dashboard {
  --bg-app: #ffffff;
  --bg-panel: #ffffff;
  --bg-panel-elevated: #f2f4f8;
  --border-subtle: #e1e4ec;
  --text-primary: #1a1d29;
  --text-secondary: #6b7180;
  --accent-bfs: #ffce00;
  --accent-dfs: #9b59d9;
  --icon-color: #2563eb;
  --danger: #d64545;

  min-height: 100vh;
  background: var(--bg-app);
  color: var(--text-primary);
  font-family: 'IBM Plex Sans', sans-serif;
  padding: 32px;
  box-sizing: border-box;
}

.dashboard-header {
  max-width: 900px;
  margin-bottom: 28px;
}

.eyebrow {
  font-family: 'IBM Plex Mono', monospace;
  font-size: 0.7rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--icon-color);
}

.dashboard-header h1 {
  margin: 0 0 10px 0;
  color: #2c3e50;
}

.subtitle {
  color: var(--text-secondary);
  font-size: 0.95rem;
  max-width: 60ch;
  margin: 0;
}

.dashboard-body {
  display: grid;
  grid-template-columns: 340px 1fr;
  gap: 24px;
  align-items: start;
}

.panel {
  background: var(--bg-panel);
  border: 1px solid var(--border-subtle);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(20, 24, 40, 0.06);
}

.panel-config {
  position: sticky;
  top: 32px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.field-label {
  display: block;
  font-family: 'IBM Plex Mono', monospace;
  font-size: 0.7rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.input-recherche {
  width: 100%;
  box-sizing: border-box;
  padding: 10px 12px;
  margin-bottom: 8px;
  background: var(--bg-panel-elevated);
  border: 1px solid var(--border-subtle);
  border-radius: 6px;
  color: var(--text-primary);
  font-family: 'IBM Plex Sans', sans-serif;
  font-size: 0.9rem;
}

.input-recherche::placeholder {
  color: var(--text-secondary);
}

.input-recherche:focus,
.select-station:focus {
  outline: 2px solid var(--accent-bfs);
  outline-offset: 1px;
}

.select-station {
  width: 100%;
  box-sizing: border-box;
  background: var(--bg-panel-elevated);
  border: 1px solid var(--border-subtle);
  border-radius: 6px;
  color: var(--text-primary);
  font-family: 'IBM Plex Sans', sans-serif;
  font-size: 0.9rem;
  padding: 4px;
}

.select-station option {
  padding: 8px;
}

.boutons-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border: 1px solid transparent;
  border-radius: 8px;
  font-family: 'IBM Plex Sans', sans-serif;
  font-weight: 600;
  font-size: 0.85rem;
  cursor: pointer;
  transition: transform 0.12s ease, filter 0.12s ease;
  color: var(--text-primary);
}

.btn:hover:not(:disabled) {
  filter: brightness(0.97);
  transform: translateY(-1px);
}

.btn:disabled {
  background: var(--bg-panel-elevated);
  color: var(--text-secondary);
  border-color: var(--border-subtle);
  cursor: not-allowed;
}

.btn:disabled .btn-icon {
  color: var(--text-secondary);
}

.btn-icon {
  font-size: 0.7rem;
  color: var(--icon-color);
}

.btn-bfs {
  background: var(--bg-panel-elevated);
  border-color: var(--accent-bfs);
}

.btn-dfs {
  background: var(--bg-panel-elevated);
  border-color: var(--accent-dfs);
}

.message-erreur {
  margin: 0;
  font-size: 0.85rem;
  color: var(--danger);
  border-left: 3px solid var(--danger);
  padding-left: 10px;
}

.panel-resultats {
  min-height: 480px;
  display: flex;
  flex-direction: column;
}

.etat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  gap: 10px;
  padding: 40px 20px;
}

.etat-titre {
  font-family: 'Barlow Condensed', sans-serif;
  font-size: 1.3rem;
  font-weight: 700;
  margin: 0;
}

.etat-texte {
  color: var(--text-secondary);
  font-size: 0.9rem;
  max-width: 40ch;
  margin: 0;
}

.spinner {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 3px solid var(--border-subtle);
  border-top-color: var(--accent-bfs);
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.resultats-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-subtle);
  margin-bottom: 16px;
}

.resultats-header h2 {
  font-size: 1.8rem;
  margin: 6px 0 0;
  text-align: left;
  color: #1a73e8;
}

.badge {
  font-family: 'IBM Plex Mono', monospace;
  font-size: 0.7rem;
  letter-spacing: 0.08em;
  padding: 3px 10px;
  border-radius: 999px;
}

.badge-bfs { background: var(--accent-bfs); color: #1a1d29; }
.badge-dfs { background: var(--accent-dfs); color: #ffffff; }

.stat-compteur {
  text-align: right;
  flex: none;
}

.stat-valeur {
  display: block;
  font-family: 'Barlow Condensed', sans-serif;
  font-size: 2rem;
  font-weight: 700;
  line-height: 1;
}

.stat-label {
  font-size: 0.7rem;
  color: var(--text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.06em;
}

.resultats-scroll {
  flex: 1;
  overflow-y: auto;
  max-height: 60vh;
  padding-right: 8px;
}

.resultats-scroll::-webkit-scrollbar {
  width: 8px;
}

.resultats-scroll::-webkit-scrollbar-track {
  background: transparent;
}

.resultats-scroll::-webkit-scrollbar-thumb {
  background: var(--border-subtle);
  border-radius: 4px;
}

@media (max-width: 860px) {
  .dashboard-body {
    grid-template-columns: 1fr;
  }

  .panel-config {
    position: static;
  }
}
</style>