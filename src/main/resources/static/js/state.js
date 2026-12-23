const memory = {};

export function load(key, fallback) {
  if (key in memory) return memory[key];
  try {
    return JSON.parse(localStorage.getItem(key)) ?? fallback;
  } catch {
    return fallback;
  }
}

export function save(key, value) {
  memory[key] = value;
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // Storage is blocked: the value stays in memory for this visit.
  }
}

export const state = { user: null, menu: [], notes: [], cart: load('cart3', {}) };

export const STAGES = ['Order received', 'Scooping', 'Out for delivery', 'Delivered'];
export const stageOf = (order) => order.status;
