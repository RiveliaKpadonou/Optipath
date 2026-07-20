<template>
  <div class="timeline" :class="algoType">
    <div class="timeline-track" aria-hidden="true"></div>

    <ol class="timeline-list">
      <li
        v-for="(station, index) in items"
        :key="`${station}-${index}`"
        class="timeline-stop"
        :style="{ '--delay': `${Math.min(index * 25, 600)}ms` }"
      >
        <span class="stop-marker">{{ pad(index + 1) }}</span>
        <div class="stop-body">
          <span class="stop-name">{{ station }}</span>
          <span v-if="index === 0" class="stop-tag">Origine</span>
        </div>
      </li>
    </ol>
  </div>
</template>

<script setup>
defineProps({
  items: {
    type: Array,
    required: true,
  },
  algoType: {
    type: String,
    required: true,
    validator: (v) => ['bfs', 'dfs'].includes(v),
  },
})

const pad = (n) => String(n).padStart(3, '0')
</script>

<style scoped>
.timeline {
  position: relative;
  padding-left: 4px;
}

.timeline-track {
  position: absolute;
  top: 6px;
  bottom: 6px;
  left: 23px;
  width: 3px;
  border-radius: 2px;
  background: var(--line-color, var(--accent-bfs));
  opacity: 0.35;
}

.timeline-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.timeline-stop {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 8px 10px 8px 0;
  animation: stop-in 0.35s ease both;
  animation-delay: var(--delay, 0ms);
}

.stop-marker {
  flex: none;
  width: 46px;
  height: 46px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  font-family: 'IBM Plex Mono', monospace;
  font-size: 0.85rem;
  font-weight: 600;
  color: var(--marker-text, #1a1d29);
  background: var(--line-color, var(--accent-bfs));
  z-index: 1;
  box-shadow: 0 0 0 4px var(--bg-panel);
}

.stop-body {
  display: flex;
  align-items: baseline;
  gap: 10px;
  min-width: 0;
}

.stop-name {
  font-family: 'IBM Plex Sans', sans-serif;
  font-size: 0.95rem;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stop-tag {
  flex: none;
  font-family: 'IBM Plex Mono', monospace;
  font-size: 0.65rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--line-color, var(--accent-bfs));
  border: 1px solid currentColor;
  border-radius: 999px;
  padding: 2px 8px;
}

.timeline.bfs { --line-color: var(--accent-bfs); --marker-text: #1a1d29; }
.timeline.dfs { --line-color: var(--accent-dfs); --marker-text: #ffffff; }

@keyframes stop-in {
  from {
    opacity: 0;
    transform: translateX(-6px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@media (prefers-reduced-motion: reduce) {
  .timeline-stop {
    animation: none;
  }
}
</style>