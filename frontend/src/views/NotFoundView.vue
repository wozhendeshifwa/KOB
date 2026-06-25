<template>
  <div class="page">
    <p class="code">404</p>
    <h1>页面不存在</h1>
    <p class="desc">你访问的地址不存在或已被移除。</p>
    <RouterLink to="/" class="back-link">返回对战</RouterLink>
  </div>
</template>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 320px;
  text-align: center;
}

.code {
  font-family: var(--font-display);
  font-size: 5rem;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.04em;
  color: var(--color-text-muted);
  opacity: 0.35;
}

h1 {
  margin-top: 12px;
  font-family: var(--font-display);
  font-size: 1.75rem;
  font-weight: 600;
  color: var(--color-text);
}

.desc {
  margin-top: 8px;
  font-size: 0.95rem;
  color: var(--color-text-muted);
}

.back-link {
  margin-top: 28px;
  padding: 10px 20px;
  border-radius: 8px;
  border: 1px solid var(--color-border);
  background: var(--color-surface);
  color: var(--color-text);
  font-size: 0.9rem;
  font-weight: 500;
  text-decoration: none;
  box-shadow: var(--shadow-nav);
  transition: color 0.2s ease, border-color 0.2s ease;
}

.back-link:hover {
  color: var(--color-text-hover);
  border-color: var(--color-rail);
}
</style>
