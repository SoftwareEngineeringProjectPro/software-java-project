/**
 * Lumière — Theme & Language Utilities
 *
 * Runs inline in <head> (before render) to prevent FOUC.
 * Exposes toggleTheme() globally for button onclick.
 */
(function () {
  'use strict';

  // ── Apply saved theme immediately (prevents flash) ──────
  var saved = localStorage.getItem('lumiere-theme') || 'light';
  document.documentElement.setAttribute('data-theme', saved);

  // ── Toggle between light and dark ──────────────────────
  window.toggleTheme = function () {
    var current = document.documentElement.getAttribute('data-theme') || 'light';
    var next    = current === 'dark' ? 'light' : 'dark';
    document.documentElement.setAttribute('data-theme', next);
    localStorage.setItem('lumiere-theme', next);
    _updateThemeIcons(next);
  };

  // ── Update all theme icon buttons on the page ───────────
  function _updateThemeIcons(theme) {
    document.querySelectorAll('[data-theme-icon]').forEach(function (el) {
      el.textContent = theme === 'dark' ? 'light_mode' : 'dark_mode';
    });
    document.querySelectorAll('[data-theme-title]').forEach(function (el) {
      el.title = theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode';
    });
  }

  // ── Sync icons once DOM is ready ────────────────────────
  document.addEventListener('DOMContentLoaded', function () {
    var current = document.documentElement.getAttribute('data-theme') || 'light';
    _updateThemeIcons(current);
  });
})();
