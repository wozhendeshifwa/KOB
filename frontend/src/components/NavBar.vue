<script setup>
import { ref, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'

const navItems = [
  { label: '对战', path: '/' },
  { label: '对局列表', path: '/matches' },
  { label: '排行榜', path: '/rank' },
]

const profileMenuItems = [
  { label: '个人中心', to: '/profile' },
  { label: '退出', action: 'logout' },
]

const route = useRoute()
const railRef = ref(null)
const linkRefs = ref({})
const profileDropdownRef = ref(null)
const profileMenuOpen = ref(false)
const cursor = ref({ left: 0, width: 0, ready: false })

function setLinkRef(path, el) {
  if (el) {
    linkRefs.value[path] = el
  }
}

function updateCursor() {
  nextTick(() => {
    const rail = railRef.value
    const activeEl = linkRefs.value[route.path]
    if (!rail || !activeEl) return

    const railRect = rail.getBoundingClientRect()
    const elRect = activeEl.getBoundingClientRect()
    cursor.value = {
      left: elRect.left - railRect.left,
      width: elRect.width,
      ready: true,
    }
  })
}

function toggleProfileMenu() {
  profileMenuOpen.value = !profileMenuOpen.value
}

function closeProfileMenu() {
  profileMenuOpen.value = false
}

function onProfileMenuAction(item) {
  closeProfileMenu()
  if (item.action === 'logout') {
    // 待实现登录系统
  }
}

function onDocumentClick(event) {
  if (!profileMenuOpen.value) return
  if (profileDropdownRef.value?.contains(event.target)) return
  closeProfileMenu()
}

function onDocumentKeydown(event) {
  if (event.key === 'Escape') closeProfileMenu()
}

onMounted(() => {
  updateCursor()
  window.addEventListener('resize', updateCursor)
  document.addEventListener('click', onDocumentClick)
  document.addEventListener('keydown', onDocumentKeydown)
})

onUnmounted(() => {
  window.removeEventListener('resize', updateCursor)
  document.removeEventListener('click', onDocumentClick)
  document.removeEventListener('keydown', onDocumentKeydown)
})

watch(() => route.path, () => {
  closeProfileMenu()
  updateCursor()
})

watch(profileMenuOpen, updateCursor)
</script>

<template>
  <header class="navbar">
    <div class="navbar-surface" aria-hidden="true" />

    <div class="navbar-inner">
      <RouterLink to="/" class="navbar-brand" aria-label="KOB — King of Battle">
        <span class="brand-mark">
          <span class="brand-flip">
            <svg
              class="brand-icon"
              xmlns="http://www.w3.org/2000/svg"
              viewBox="0 0 48 48"
              fill="none"
              aria-hidden="true"
            >
            <g class="logo-crown">
              <path
                d="M7 22 11 9 16.5 16.5 24 6 31.5 16.5 37 9 41 22V26H7V22Z"
                fill="currentColor"
              />
              <circle class="logo-jewel logo-jewel--center" cx="24" cy="13.5" r="1.75" />
              <circle class="logo-jewel" cx="14" cy="17.5" r="1.25" />
              <circle class="logo-jewel" cx="34" cy="17.5" r="1.25" />
              <rect x="7" y="26" width="34" height="4" rx="1" class="logo-band" />
            </g>
            <g class="logo-swords">
              <path
                d="M24 28.5 15.5 40.5 17.2 42 24 34.8 30.8 42 32.5 40.5 24 28.5Z"
                class="logo-blade"
              />
              <path
                d="M13.5 38.5 15.5 40.5M34.5 38.5 32.5 40.5"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
              />
              <rect x="22.25" y="28.5" width="3.5" height="13" rx="0.5" fill="currentColor" />
              <rect x="18.5" y="31.5" width="11" height="2.5" rx="0.5" class="logo-guard" />
              <path
                d="M24 41.5v2.5"
                stroke="currentColor"
                stroke-width="2.5"
                stroke-linecap="round"
              />
            </g>
          </svg>
          </span>
        </span>
        <span class="brand-name">KOB</span>
      </RouterLink>

      <nav ref="railRef" class="navbar-rail" aria-label="主导航">
        <div class="rail-track" aria-hidden="true">
          <span class="rail-track-line" />
        </div>

        <div
          class="rail-cursor"
          :class="{ 'rail-cursor--ready': cursor.ready }"
          :style="{ transform: `translateX(${cursor.left}px)`, width: `${cursor.width}px` }"
          aria-hidden="true"
        >
          <span class="rail-cursor-beam" />
          <span class="rail-cursor-node" />
        </div>

        <RouterLink
          v-for="(item, index) in navItems"
          :key="item.path"
          :ref="(el) => setLinkRef(item.path, el?.$el ?? el)"
          :to="item.path"
          class="rail-link"
          :style="{ '--stagger': `${index * 70 + 140}ms` }"
        >
          {{ item.label }}
        </RouterLink>

        <div
          ref="profileDropdownRef"
          class="rail-link-dropdown"
          :style="{ '--stagger': `${navItems.length * 70 + 140}ms` }"
        >
          <button
            type="button"
            :ref="(el) => setLinkRef('/profile', el)"
            class="rail-link rail-link-dropdown-trigger"
            :class="{
              'rail-link--active': route.path === '/profile',
              'rail-link-dropdown-trigger--open': profileMenuOpen,
            }"
            aria-haspopup="menu"
            :aria-expanded="profileMenuOpen"
            @click.stop="toggleProfileMenu"
          >
            个人中心
            <svg
              class="rail-link-chevron"
              xmlns="http://www.w3.org/2000/svg"
              viewBox="0 0 16 16"
              fill="none"
              aria-hidden="true"
            >
              <path
                d="M4 6l4 4 4-4"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
            </svg>
          </button>

          <Transition name="rail-dropdown">
            <div
              v-show="profileMenuOpen"
              class="rail-dropdown-menu"
              role="menu"
              aria-label="个人中心菜单"
            >
              <template v-for="item in profileMenuItems" :key="item.label">
                <RouterLink
                  v-if="item.to"
                  :to="item.to"
                  class="rail-dropdown-item"
                  role="menuitem"
                  @click="closeProfileMenu"
                >
                  {{ item.label }}
                </RouterLink>
                <button
                  v-else
                  type="button"
                  class="rail-dropdown-item"
                  role="menuitem"
                  @click="onProfileMenuAction(item)"
                >
                  {{ item.label }}
                </button>
              </template>
            </div>
          </Transition>
        </div>
      </nav>

      <div class="navbar-status">
        <span class="status-divider" aria-hidden="true" />
        <span class="status-avatar" aria-hidden="true" />
      </div>
    </div>
  </header>
</template>

<style scoped>
.navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  isolation: isolate;
}

.navbar-surface {
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0.9);
  border-bottom: 1px solid var(--color-border);
  box-shadow: var(--shadow-nav);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
}

.navbar-surface::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(
    ellipse 70% 100% at 50% -40%,
    rgba(0, 0, 0, 0.02),
    transparent 65%
  );
  pointer-events: none;
}

.navbar-surface::after {
  content: '';
  position: absolute;
  inset: 0;
  opacity: 0.2;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.85' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E");
  mix-blend-mode: multiply;
  pointer-events: none;
}

.navbar-inner {
  position: relative;
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  max-width: 1440px;
  height: 80px;
  margin: 0 auto;
  padding: 0 48px;
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: 16px;
  text-decoration: none;
  justify-self: start;
  animation: brand-in 0.6s cubic-bezier(0.22, 1, 0.36, 1) both;
}

.navbar-brand:hover .brand-flip {
  animation: logo-tilt-flip 0.65s cubic-bezier(0.22, 1, 0.36, 1) forwards;
}

.brand-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  background: var(--color-surface);
  perspective: 480px;
}

.brand-flip {
  display: flex;
  align-items: center;
  justify-content: center;
  transform-style: preserve-3d;
  backface-visibility: hidden;
  will-change: transform;
  transition: transform 0.45s cubic-bezier(0.22, 1, 0.36, 1);
}

.brand-icon {
  width: 28px;
  height: 28px;
  color: #18181b;
  overflow: visible;
}

.logo-crown,
.logo-swords {
  transform-origin: center;
}

@keyframes logo-tilt-flip {
  0% {
    transform: rotateY(0deg) rotateX(0deg) rotateZ(0deg);
  }
  35% {
    transform: rotateY(160deg) rotateX(18deg) rotateZ(-10deg);
  }
  65% {
    transform: rotateY(320deg) rotateX(10deg) rotateZ(-5deg);
  }
  100% {
    transform: rotateY(360deg) rotateX(12deg) rotateZ(-6deg);
  }
}

.logo-jewel {
  fill: #71717a;
}

.logo-jewel--center {
  fill: #a1a1aa;
  transform-origin: 24px 13.5px;
}

.logo-band {
  fill: #3f3f46;
}

.logo-blade {
  fill: #52525b;
}

.logo-guard {
  fill: #3f3f46;
}

.brand-name {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.06em;
  color: var(--color-text);
}

.navbar-rail {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  padding-bottom: 14px;
}

.rail-track {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 1px;
  overflow: hidden;
}

.rail-track-line {
  display: block;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent 0%,
    var(--color-rail) 20%,
    var(--color-rail) 80%,
    transparent 100%
  );
}

.rail-cursor {
  position: absolute;
  bottom: 0;
  left: 0;
  height: 3px;
  opacity: 0;
  pointer-events: none;
  transition:
    transform 0.32s cubic-bezier(0.22, 1, 0.36, 1),
    width 0.32s cubic-bezier(0.22, 1, 0.36, 1),
    opacity 0.25s ease;
}

.rail-cursor--ready {
  opacity: 1;
}

.rail-cursor-beam {
  position: absolute;
  inset: 0;
  background: var(--color-accent);
  box-shadow: 0 0 8px rgba(0, 0, 0, 0.12);
}

.rail-cursor-node {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--color-accent);
  box-shadow: 0 0 4px rgba(0, 0, 0, 0.2);
  transform: translate(-50%, -50%);
}

.rail-link {
  position: relative;
  padding: 12px 28px;
  font-size: 15px;
  font-weight: 500;
  letter-spacing: 0.1em;
  color: var(--color-text-muted);
  text-decoration: none;
  white-space: nowrap;
  transition:
    color 0.25s ease,
    transform 0.25s cubic-bezier(0.22, 1, 0.36, 1);
  animation: link-in 0.55s cubic-bezier(0.22, 1, 0.36, 1) both;
  animation-delay: var(--stagger);
}

.rail-link:hover {
  color: var(--color-text-hover);
  transform: translateY(-2px);
}

.rail-link.router-link-active,
.rail-link--active {
  color: var(--color-text);
  font-weight: 600;
  letter-spacing: 0.12em;
}

.rail-link-dropdown {
  position: relative;
  animation: link-in 0.55s cubic-bezier(0.22, 1, 0.36, 1) both;
  animation-delay: var(--stagger);
}

.rail-link-dropdown-trigger {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border: none;
  background: none;
  cursor: pointer;
  font: inherit;
}

.rail-link-chevron {
  width: 14px;
  height: 14px;
  opacity: 0.65;
  transition: transform 0.25s ease;
}

.rail-link-dropdown-trigger--open .rail-link-chevron {
  transform: rotate(180deg);
}

.rail-dropdown-menu {
  position: absolute;
  top: calc(100% + 10px);
  left: 50%;
  z-index: 120;
  min-width: 148px;
  padding: 6px;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: var(--shadow-nav);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  transform: translateX(-50%);
}

.rail-dropdown-item {
  display: block;
  width: 100%;
  padding: 10px 14px;
  border: none;
  border-radius: 6px;
  background: none;
  color: var(--color-text-muted);
  font: inherit;
  font-size: 14px;
  font-weight: 500;
  letter-spacing: 0.06em;
  text-align: left;
  text-decoration: none;
  white-space: nowrap;
  cursor: pointer;
  transition:
    color 0.2s ease,
    background-color 0.2s ease;
}

.rail-dropdown-item:hover {
  color: var(--color-text);
  background: var(--color-bg);
}

.rail-dropdown-enter-active,
.rail-dropdown-leave-active {
  transition:
    opacity 0.18s ease,
    transform 0.18s ease;
}

.rail-dropdown-enter-from,
.rail-dropdown-leave-to {
  opacity: 0;
  transform: translateX(-50%) translateY(-6px);
}

.navbar-status {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 20px;
  justify-self: end;
}

.status-divider {
  width: 1px;
  height: 28px;
  background: linear-gradient(
    180deg,
    transparent,
    var(--color-border) 50%,
    transparent
  );
}

.status-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid var(--color-border);
  background: var(--color-bg);
}

@keyframes brand-in {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes link-in {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 900px) {
  .navbar-inner {
    padding: 0 24px;
    height: 72px;
  }

  .rail-link {
    padding: 10px 16px;
    font-size: 14px;
    letter-spacing: 0.06em;
  }

  .brand-name {
    font-size: 18px;
  }

  .status-divider,
  .status-avatar {
    display: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .navbar-brand:hover .brand-flip {
    animation: none;
    transform: rotateX(8deg) rotateZ(-4deg);
  }
}
</style>
