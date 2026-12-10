/**
 * Guru-Sobat A2UI v1.0 Custom Catalog (`guru_sobat_math_v1`) for Web.
 *
 * Zero-dependency, 100% offline-ready (ANBK) declarative UI engine for Cloud Gemini turns.
 * Mirrors the Android Jetpack Compose `A2uiCatalog.kt` & `A2uiSurfaceRenderer.kt` schema.
 */
(function (global) {
  "use strict";

  const PROTOCOL_VERSION = "1.0";
  const CATALOG_ID = "guru_sobat_math_v1";

  const COMPLETED_FENCE_RE = /```a2ui\s*\n([\s\S]*?)```/i;
  const STREAMING_FENCE_RE = /```a2ui[\s\S]*$/i;

  function buildCloudPromptDirective(isEnglish) {
    const langNote = isEnglish
      ? "Keep all labels, prompts, and hints inside the A2UI JSON in natural English."
      : "Gunakan Bahasa Indonesia yang ramah untuk semua label, prompt, dan petunjuk di dalam JSON A2UI.";

    return [
      "[OPTIONAL A2UI INTERACTIVE SURFACE - CLOUD ONLY]",
      `After your 2-4 sentence Socratic response, ONLY when an interactive math widget genuinely helps the student (e.g., choosing the next step, filling a missing term, or revealing an optional hint), you MAY append ONE fenced \`\`\`a2ui\`\`\` JSON block using catalog "${CATALOG_ID}".`,
      "Rules:",
      "- Never leak the final answer inside the A2UI JSON.",
      `- ${langNote}`,
      '- Allowed components in "components":',
      '  1. "Column": { "children": ["id1", "id2"] }',
      '  2. "Row": { "children": ["id1", "id2"] }',
      '  3. "MathKatexCard": { "title": "...", "latex": "$...$", "caption": "...", "tone": "info|success|warning" }',
      '  4. "SocraticStepChoice": { "prompt": "...", "options": [{ "id": "...", "label": "..." }], "actionName": "submit_step_choice" }',
      '  5. "EquationFillBlank": { "prompt": "...", "prefix": "3x = 14 + ", "placeholder": "?", "suffix": "", "submitLabel": "Cek Langkah", "bindPath": "blankAnswer", "actionName": "submit_fill_blank" }',
      '  6. "HintAccordion": { "title": "...", "body": "...", "levelLabel": "Level 2", "initiallyExpanded": false }',
      "- Envelope format:",
      "```a2ui",
      `{"version":"1.0","surfaceId":"socratic-turn","catalogId":"${CATALOG_ID}","rootId":"root","dataModel":{"blankAnswer":""},"components":[{"id":"root","component":{"Column":{"children":["c1"]}}},{"id":"c1","component":{"SocraticStepChoice":{"prompt":"...","options":[{"id":"opt1","label":"..."}],"actionName":"submit_step_choice"}}}]}`,
      "```"
    ].join("\n");
  }

  function stripStreamingA2uiBlock(rawText) {
    if (!rawText) return "";
    return String(rawText)
      .replace(new RegExp(COMPLETED_FENCE_RE.source, "gi"), "")
      .replace(STREAMING_FENCE_RE, "")
      .trimEnd();
  }

  function parseSurfaceJson(jsonText) {
    if (!jsonText || !jsonText.trim()) return null;
    try {
      const root = JSON.parse(jsonText);
      if (!root || typeof root !== "object") return null;
      const catalogId = root.catalogId || CATALOG_ID;
      if (catalogId !== CATALOG_ID) return null;
      if (!Array.isArray(root.components)) return null;

      const components = new Map();
      for (const item of root.components) {
        if (!item || typeof item !== "object" || !item.id || !item.component) continue;
        components.set(String(item.id), item.component);
      }

      const rootId = root.rootId || "root";
      if (!components.has(rootId)) return null;

      return {
        version: root.version || PROTOCOL_VERSION,
        surfaceId: root.surfaceId || "socratic-turn",
        catalogId,
        rootId,
        dataModel: Object.assign({}, root.dataModel || {}),
        components
      };
    } catch (_) {
      return null;
    }
  }

  function extractAndParse(rawText) {
    if (!rawText) return { cleanText: "", surface: null };
    const match = COMPLETED_FENCE_RE.exec(rawText);
    if (!match) {
      return { cleanText: stripStreamingA2uiBlock(rawText), surface: null };
    }
    const cleanText = rawText.replace(new RegExp(COMPLETED_FENCE_RE.source, "gi"), "").trim();
    const surface = parseSurfaceJson(match[1]);
    return { cleanText, surface };
  }

  function renderSurface(surface, { onAction, renderMath } = {}) {
    if (!surface || !surface.components) return null;

    const dataState = Object.assign({}, surface.dataModel || {});
    const wrapper = document.createElement("div");
    wrapper.className = "a2ui-surface-container mt-3 space-y-2.5";
    wrapper.setAttribute("data-a2ui-surface", surface.surfaceId);

    const visited = new Set();
    const rootEl = renderNode(surface, surface.rootId, dataState, visited, onAction);
    if (!rootEl) return null;

    wrapper.appendChild(rootEl);
    if (typeof renderMath === "function") {
      renderMath(wrapper);
    }
    return wrapper;
  }

  function renderNode(surface, nodeId, dataState, visited, onAction) {
    if (!nodeId || visited.has(nodeId)) return null;
    const comp = surface.components.get(nodeId);
    if (!comp || typeof comp !== "object") return null;

    const nextVisited = new Set(visited);
    nextVisited.add(nodeId);

    if (comp.Column) {
      const col = document.createElement("div");
      col.className = "flex flex-col gap-2.5";
      const children = Array.isArray(comp.Column.children) ? comp.Column.children : [];
      for (const childId of children) {
        const childEl = renderNode(surface, childId, dataState, nextVisited, onAction);
        if (childEl) col.appendChild(childEl);
      }
      return col;
    }

    if (comp.Row) {
      const row = document.createElement("div");
      row.className = "grid grid-cols-1 sm:grid-cols-2 gap-2.5";
      const children = Array.isArray(comp.Row.children) ? comp.Row.children : [];
      for (const childId of children) {
        const childEl = renderNode(surface, childId, dataState, nextVisited, onAction);
        if (childEl) row.appendChild(childEl);
      }
      return row;
    }

    if (comp.MathKatexCard) {
      return renderMathKatexCard(comp.MathKatexCard);
    }

    if (comp.SocraticStepChoice) {
      return renderSocraticStepChoice(comp.SocraticStepChoice, surface.surfaceId, onAction);
    }

    if (comp.EquationFillBlank) {
      return renderEquationFillBlank(comp.EquationFillBlank, surface.surfaceId, dataState, onAction);
    }

    if (comp.HintAccordion) {
      return renderHintAccordion(comp.HintAccordion);
    }

    return null;
  }

  function renderMathKatexCard(cfg) {
    const tone = String(cfg.tone || "info").toLowerCase();
    const toneStyles = {
      success: "bg-emerald-50/90 border-emerald-200 text-emerald-900",
      warning: "bg-amber-50/90 border-amber-200 text-amber-900",
      info: "bg-blue-50/90 border-blue-200 text-blue-900"
    }[tone] || "bg-blue-50/90 border-blue-200 text-blue-900";

    const card = document.createElement("div");
    card.className = `rounded-xl border p-3.5 ${toneStyles}`;

    if (cfg.title) {
      const title = document.createElement("div");
      title.className = "text-xs font-bold mb-1 flex items-center gap-1.5";
      title.textContent = `ƒ ${cfg.title}`;
      card.appendChild(title);
    }

    const formula = document.createElement("div");
    formula.className = "text-[15px] font-semibold text-slate-900 py-1";
    formula.textContent = cfg.latex || "";
    card.appendChild(formula);

    if (cfg.caption) {
      const caption = document.createElement("div");
      caption.className = "text-xs text-slate-600 mt-1";
      caption.textContent = cfg.caption;
      card.appendChild(caption);
    }

    return card;
  }

  function renderSocraticStepChoice(cfg, surfaceId, onAction) {
    const box = document.createElement("div");
    box.className = "rounded-xl border border-slate-200 bg-slate-50/80 p-3.5";

    if (cfg.prompt) {
      const prompt = document.createElement("div");
      prompt.className = "text-xs font-semibold text-slate-800 mb-2.5";
      prompt.textContent = cfg.prompt;
      box.appendChild(prompt);
    }

    const chips = document.createElement("div");
    chips.className = "flex flex-wrap gap-2";

    let locked = false;
    const options = Array.isArray(cfg.options) ? cfg.options : [];
    for (const opt of options) {
      if (!opt || !opt.label) continue;
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className =
        "px-3 py-1.5 rounded-lg border border-slate-300 bg-white hover:bg-blue-50 hover:border-blue-400 text-xs font-medium text-slate-800 transition cursor-pointer";
      btn.textContent = opt.label;
      btn.addEventListener("click", () => {
        if (locked) return;
        locked = true;
        chips.querySelectorAll("button").forEach(b => {
          b.disabled = true;
          b.classList.add("opacity-60", "cursor-default");
        });
        btn.classList.remove("bg-white", "text-slate-800", "opacity-60");
        btn.classList.add("bg-blue-600", "border-blue-600", "text-white");
        if (typeof onAction === "function") {
          onAction({
            surfaceId,
            actionName: cfg.actionName || "submit_step_choice",
            userMessageText: opt.label,
            payload: { optionId: opt.id || "", label: opt.label }
          });
        }
      });
      chips.appendChild(btn);
    }

    box.appendChild(chips);
    return box;
  }

  function renderEquationFillBlank(cfg, surfaceId, dataState, onAction) {
    const box = document.createElement("div");
    box.className = "rounded-xl border border-slate-200 bg-slate-50/80 p-3.5";

    if (cfg.prompt) {
      const prompt = document.createElement("div");
      prompt.className = "text-xs font-semibold text-slate-800 mb-2";
      prompt.textContent = cfg.prompt;
      box.appendChild(prompt);
    }

    const row = document.createElement("div");
    row.className = "flex flex-wrap items-center gap-2";

    const prefix = cfg.prefix || "";
    const suffix = cfg.suffix || "";
    const bindPath = cfg.bindPath || "blankAnswer";

    if (prefix) {
      const pre = document.createElement("span");
      pre.className = "font-mono text-sm font-semibold text-slate-800";
      pre.textContent = prefix;
      row.appendChild(pre);
    }

    const input = document.createElement("input");
    input.type = "text";
    input.value = dataState[bindPath] || "";
    input.placeholder = cfg.placeholder || "?";
    input.className =
      "w-28 px-2.5 py-1.5 rounded-lg border border-slate-300 bg-white font-mono text-sm font-semibold text-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500";
    input.addEventListener("input", () => {
      dataState[bindPath] = input.value;
    });
    row.appendChild(input);

    if (suffix) {
      const suf = document.createElement("span");
      suf.className = "font-mono text-sm font-semibold text-slate-800";
      suf.textContent = suffix;
      row.appendChild(suf);
    }

    const submitBtn = document.createElement("button");
    submitBtn.type = "button";
    submitBtn.className =
      "px-3 py-1.5 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-xs font-semibold transition cursor-pointer";
    submitBtn.textContent = cfg.submitLabel || "Cek Langkah";

    const submit = () => {
      const val = input.value.trim();
      if (!val || submitBtn.disabled) return;
      submitBtn.disabled = true;
      input.disabled = true;
      submitBtn.classList.add("opacity-60", "cursor-default");
      const assembled = `${prefix}${val}${suffix}`.trim();
      if (typeof onAction === "function") {
        onAction({
          surfaceId,
          actionName: cfg.actionName || "submit_fill_blank",
          userMessageText: assembled,
          payload: { [bindPath]: val }
        });
      }
    };

    submitBtn.addEventListener("click", submit);
    input.addEventListener("keydown", e => {
      if (e.key === "Enter") {
        e.preventDefault();
        submit();
      }
    });

    row.appendChild(submitBtn);
    box.appendChild(row);
    return box;
  }

  function renderHintAccordion(cfg) {
    const details = document.createElement("details");
    details.className = "rounded-xl border border-amber-200 bg-amber-50/90 p-3";
    if (cfg.initiallyExpanded) {
      details.open = true;
    }

    const summary = document.createElement("summary");
    summary.className =
      "text-xs font-bold text-amber-900 cursor-pointer select-none flex items-center justify-between gap-2";

    const left = document.createElement("span");
    left.textContent = `💡 ${cfg.title || "Petunjuk"}`;
    summary.appendChild(left);

    if (cfg.levelLabel) {
      const badge = document.createElement("span");
      badge.className =
        "text-[10px] font-semibold px-2 py-0.5 rounded-full bg-amber-100 text-amber-900 border border-amber-200";
      badge.textContent = cfg.levelLabel;
      summary.appendChild(badge);
    }

    const body = document.createElement("div");
    body.className = "text-xs text-slate-700 leading-relaxed mt-2 pt-2 border-t border-amber-200/70";
    body.textContent = cfg.body || "";

    details.appendChild(summary);
    details.appendChild(body);
    return details;
  }

  global.GuruSobatA2UI = {
    PROTOCOL_VERSION,
    CATALOG_ID,
    buildCloudPromptDirective,
    stripStreamingA2uiBlock,
    parseSurfaceJson,
    extractAndParse,
    renderSurface
  };
})(window);
