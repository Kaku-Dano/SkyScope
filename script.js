
    (function () {
      const STORAGE_KEY = 'skyscope_records_ethiopia_v1';
      const SITES_STORAGE_KEY = 'skyscope_sites_ethiopia_v1';

      const defaultSites = [
        { id: 'bale-mountains', name: 'Bale Mountains Plateau', bortle: 2, coords: '6.83° N, 39.73° E', bestFor: 'Deep-Sky & Light Survey' },
        { id: 'entoto-eorc', name: 'Entoto Observatory (EORC)', bortle: 4, coords: '9.10° N, 38.76° E', bestFor: 'Deep-Sky & Satellite Pass' },
        { id: 'sululta-plains', name: 'Sululta Plains', bortle: 5, coords: '9.18° N, 38.75° E', bestFor: 'Satellite Pass & Planetary' },
        { id: 'sit-rooftop', name: 'SIT Campus Rooftop', bortle: 7, coords: '8.88° N, 38.81° E', bestFor: 'Satellite Pass & Light Survey' }
      ];

      let sites = defaultSites.map(s => ({ ...s }));
      try {
  const rawSites = localStorage.getItem(SITES_STORAGE_KEY);
  if (rawSites) {
    const parsedSites = JSON.parse(rawSites);
    if (Array.isArray(parsedSites) && parsedSites.length) sites = parsedSites;
  }
} catch (e) {}

function saveSites() {
  try { localStorage.setItem(SITES_STORAGE_KEY, JSON.stringify(sites)); } catch (e) {}
}

      const defaultRecords = [
        { id: 1, date: '2026-12-06', siteId: 'bale-mountains', siteName: 'Bale Mountains Plateau', type: 'deep-sky', target: 'M31 Andromeda Galaxy', cloud: 6, moon: 10, transparency: 9, score: 94 },
        { id: 2, date: '2026-12-04', siteId: 'entoto-eorc', siteName: 'Entoto Observatory (EORC)', type: 'satellite', target: 'ISS Zenith Pass (-3.8m)', cloud: 14, moon: 22, transparency: 8, score: 85 },
        { id: 3, date: '2026-12-01', siteId: 'bale-mountains', siteName: 'Bale Mountains Plateau', type: 'light-pollution', target: 'Zenith SQM-L Survey', cloud: 8, moon: 5, transparency: 9, score: 92 },
        { id: 4, date: '2026-11-28', siteId: 'sululta-plains', siteName: 'Sululta Plains', type: 'satellite', target: 'ETRSS-1 Sun-Sync Pass', cloud: 18, moon: 38, transparency: 7, score: 76 },
        { id: 5, date: '2026-11-24', siteId: 'sit-rooftop', siteName: 'SIT Campus Rooftop', type: 'light-pollution', target: 'Addis Urban Skyglow Baseline', cloud: 12, moon: 60, transparency: 6, score: 48 },
        { id: 6, date: '2026-11-20', siteId: 'entoto-eorc', siteName: 'Entoto Observatory (EORC)', type: 'deep-sky', target: 'M42 Orion Nebula', cloud: 16, moon: 12, transparency: 8, score: 82 }
      ];

      let records = defaultRecords.slice();
      try {
        const raw = localStorage.getItem(STORAGE_KEY);
        if (raw) {
          const parsed = JSON.parse(raw);
          if (Array.isArray(parsed) && parsed.length) records = parsed;
        }
      } catch (e) {}

      let activeObsType = 'deep-sky';
      let activeFilterType = 'all';
      let activeRecordSort = 'date-desc';
      let siteSortKey = 'score';
      let siteSortDir = 'desc';
      let userEditedTarget = false;

      const defaultTargets = {
        'deep-sky': 'M31 Andromeda Galaxy',
        'satellite': 'ISS Zenith Pass',
        'light-pollution': 'Zenith SQM-L Survey'
      };

      const siteSelect = document.getElementById('input-site');
      const targetInput = document.getElementById('input-target');
      const cloudSlider = document.getElementById('slider-cloud');
      const moonSlider = document.getElementById('slider-moon');
      const transSlider = document.getElementById('slider-transparency');

      targetInput.addEventListener('input', () => {
        const val = targetInput.value.trim();
        if (!val) {
          userEditedTarget = false;
        } else {
          userEditedTarget = !Object.values(defaultTargets).includes(val);
        }
      });

      function calculateScore(bortle, type, cloud, moon, trans) {
        let raw = 100;
        let cloudPenalty = 0;
        let moonPenalty = 0;
        let bortlePenalty = 0;
        let transBonus = trans * 2;

        if (type === 'deep-sky') {
          cloudPenalty = Math.round(cloud * 0.65);
          moonPenalty = Math.round(moon * 0.35);
          bortlePenalty = (bortle - 1) * 5;
          raw = 86 - cloudPenalty - moonPenalty - bortlePenalty + transBonus;
        } else if (type === 'satellite') {
          cloudPenalty = Math.round(cloud * 0.75);
          moonPenalty = Math.round(moon * 0.10);
          bortlePenalty = (bortle - 1) * 1.5;
          raw = 84 - cloudPenalty - moonPenalty - bortlePenalty + transBonus;
        } else {
          cloudPenalty = Math.round(cloud * 0.50);
          moonPenalty = Math.round(moon * 0.25);
          bortlePenalty = (bortle - 1) * 6;
          raw = 88 - cloudPenalty - moonPenalty - bortlePenalty + transBonus;
        }

        const score = Math.max(0, Math.min(100, Math.round(raw)));
        return { score, cloudPenalty, moonPenalty, transBonus };
      }

      function updateLiveScorer() {
        const site = sites.find(s => s.id === siteSelect.value) || sites[0];
        const cloud = Number(cloudSlider.value);
        const moon = Number(moonSlider.value);
        const trans = Number(transSlider.value);

        document.getElementById('val-cloud').textContent = cloud + '%';
        document.getElementById('val-moon').textContent = moon + '%';
        document.getElementById('val-transparency').textContent = trans + ' / 10';
        document.getElementById('live-site-bortle').textContent = 'Bortle ' + site.bortle;

        const res = calculateScore(site.bortle, activeObsType, cloud, moon, trans);
        document.getElementById('live-score').textContent = res.score;
        document.getElementById('breakdown-cloud').textContent = (100 - cloud) + '% clear';
        document.getElementById('breakdown-moon').textContent = '-' + res.moonPenalty + ' pts';
        document.getElementById('breakdown-trans').textContent = '+' + res.transBonus + ' pts';

        const modelNames = {
          'deep-sky': 'DeepSkySession.calculateScore()',
          'satellite': 'SatellitePassSession.calculateScore()',
          'light-pollution': 'LightPollutionSurvey.calculateScore()'
        };
        document.getElementById('score-model-label').textContent = modelNames[activeObsType];

        const badge = document.getElementById('score-tier-badge');
        const advice = document.getElementById('score-advice');
        if (res.score >= 80) {
          badge.textContent = 'Excellent';
          badge.className = 'px-2.5 py-1 rounded-full bg-success-container text-on-success-container font-label text-label-md';
          advice.textContent = 'Strong observing window. Minimal interference for your selected session type.';
        } else if (res.score >= 55) {
          badge.textContent = 'Fair';
          badge.className = 'px-2.5 py-1 rounded-full bg-warning-container text-on-warning-container font-label text-label-md';
          advice.textContent = 'Usable conditions, though moonlight or cloud patches may limit faint targets.';
        } else {
          badge.textContent = 'Poor';
          badge.className = 'px-2.5 py-1 rounded-full bg-error-container text-on-error-container font-label text-label-md';
          advice.textContent = 'Heavy interference detected. Consider relocating to a lower-Bortle site or rescheduling.';
        }
      }

      // Observation Type radio cards + Smart Target Defaults
      const obsCards = document.querySelectorAll('.obs-type-card');
      obsCards.forEach(card => {
        function selectCard() {
          activeObsType = card.getAttribute('data-obs-type');
          obsCards.forEach(c => {
            const isSelected = c === card;
            c.setAttribute('aria-checked', String(isSelected));
            c.classList.toggle('border-2', isSelected);
            c.classList.toggle('border-primary', isSelected);
            c.classList.toggle('border', !isSelected);
            c.classList.toggle('border-outline-variant', !isSelected);
          });
          const nextDefault = defaultTargets[activeObsType] || 'M31 Andromeda Galaxy';
          targetInput.placeholder = 'e.g., ' + nextDefault;
          if (!userEditedTarget) {
            targetInput.value = nextDefault;
          }
          updateLiveScorer();
        }
        card.addEventListener('click', selectCard);
        card.addEventListener('keydown', e => {
          if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            selectCard();
          }
        });
      });

      [siteSelect, cloudSlider, moonSlider, transSlider].forEach(el => {
        el.addEventListener('input', updateLiveScorer);
      });

      // Save Observation
      document.getElementById('btn-save-observation').addEventListener('click', () => {
        const site = sites.find(s => s.id === siteSelect.value) || sites[0];
        const cloud = Number(cloudSlider.value);
        const moon = Number(moonSlider.value);
        const trans = Number(transSlider.value);
        const res = calculateScore(site.bortle, activeObsType, cloud, moon, trans);
        const newRec = {
          id: Date.now(),
          date: new Date().toISOString().slice(0, 10),
          siteId: site.id,
          siteName: site.name,
          type: activeObsType,
          target: targetInput.value.trim() || defaultTargets[activeObsType],
          cloud,
          moon,
          transparency: trans,
          score: res.score
        };
        records.unshift(newRec);
        try { localStorage.setItem(STORAGE_KEY, JSON.stringify(records)); } catch (e) {}

        const fb = document.getElementById('save-feedback');
        fb.classList.remove('hidden');
        setTimeout(() => fb.classList.add('hidden'), 2400);
        renderAllTables();
      });

            // Tabs switching
      const tabs = [
        { tab: document.getElementById('tab-log'), panel: document.getElementById('panel-log') },
        { tab: document.getElementById('tab-compare'), panel: document.getElementById('panel-compare') },
        { tab: document.getElementById('tab-records'), panel: document.getElementById('panel-records') }
      ].filter(item => item.tab && item.panel);

      function activateTab(targetTab) {
        tabs.forEach(item => {
          const active = item.tab === targetTab;
          item.tab.setAttribute('aria-selected', String(active));
          item.tab.setAttribute('tabindex', active ? '0' : '-1');
          item.tab.classList.toggle('border-primary', active);
          item.tab.classList.toggle('text-primary', active);
          item.tab.classList.toggle('border-transparent', !active);
          item.tab.classList.toggle('text-on-surface-variant', !active);
          if (active) {
            item.panel.removeAttribute('hidden');
            item.panel.style.display = '';
          } else {
            item.panel.setAttribute('hidden', '');
            item.panel.style.display = 'none';
          }
        });
      }

      tabs.forEach(({ tab }) => {
        tab.addEventListener('click', () => activateTab(tab));
      });

      if (tabs.length) activateTab(tabs[0].tab);


      function getSiteAvgScore(site) {
        const siteRecs = records.filter(r => r.siteId === site.id);
        return siteRecs.length
          ? Math.round(siteRecs.reduce((acc, r) => acc + r.score, 0) / siteRecs.length)
          : Math.max(30, 98 - site.bortle * 7);
      }

      function syncSiteDropdown() {
        const prev = siteSelect.value;
        siteSelect.innerHTML = sites.map(s => `<option value="${s.id}">${s.name} (Bortle ${s.bortle})</option>`).join('');
        if (sites.some(s => s.id === prev)) siteSelect.value = prev;
      }

      // Render Site Comparison & Saved Records
      function renderAllTables() {
        document.getElementById('stat-total-sessions').textContent = String(records.length);
        document.getElementById('stat-total-sites').textContent = String(sites.length);

        const enrichedSites = sites.map(site => ({ ...site, avgScore: getSiteAvgScore(site) }));
        enrichedSites.sort((a, b) => {
          const cmp = siteSortKey === 'bortle' ? (a.bortle - b.bortle) : (a.avgScore - b.avgScore);
          return siteSortDir === 'asc' ? cmp : -cmp;
        });

        // Update hero recommendation
        const topSite = enrichedSites.slice().sort((a, b) => b.avgScore - a.avgScore)[0];
        if (topSite) {
          document.getElementById('hero-best-site').textContent = topSite.name;
          document.getElementById('hero-best-meta').textContent = `Bortle ${topSite.bortle} · Ideal for ${topSite.bestFor}`;
          document.getElementById('hero-best-score').textContent = `${topSite.avgScore} / 100`;
        }

        const sitesBody = document.getElementById('sites-table-body');
        sitesBody.innerHTML = enrichedSites.map(site => `
          <tr class="hover:bg-surface-container-low transition-colors duration-state-change">
            <td class="px-gutter-md py-gutter-sm font-title text-title-md text-on-surface">${site.name}</td>
            <td class="px-gutter-md py-gutter-sm font-mono text-mono-md text-on-surface-variant tabular-nums">Bortle ${site.bortle}</td>
            <td class="px-gutter-md py-gutter-sm font-mono text-mono-md text-on-surface-variant tabular-nums">${site.coords}</td>
            <td class="px-gutter-md py-gutter-sm font-mono text-mono-md text-primary tabular-nums">${site.avgScore} / 100</td>
            <td class="px-gutter-md py-gutter-sm font-body text-body-md text-on-surface-variant">${site.bestFor}</td>
            <td class="px-gutter-md py-gutter-sm text-right whitespace-nowrap">
              <div class="inline-flex items-center gap-gutter-xs">
                <button type="button" data-log-site="${site.id}" class="btn-log-here px-gutter-sm py-1 rounded bg-secondary-container text-on-secondary-container font-label text-label-md hover:opacity-90">Log here</button>
                <button type="button" data-edit-site="${site.id}" class="btn-edit-site px-gutter-sm py-1 rounded border border-outline-variant bg-surface-container-lowest text-on-surface font-label text-label-md hover:bg-surface-container-low">Edit</button>
              </div>
            </td>
          </tr>
        `).join('');

        // Wire row actions
        sitesBody.querySelectorAll('.btn-log-here').forEach(btn => {
          btn.addEventListener('click', () => {
            siteSelect.value = btn.getAttribute('data-log-site');
            updateLiveScorer();
            activateTab(document.getElementById('tab-log'));
          });
        });

        sitesBody.querySelectorAll('.btn-edit-site').forEach(btn => {
          btn.addEventListener('click', () => {
            const site = sites.find(s => s.id === btn.getAttribute('data-edit-site'));
            if (!site) return;
            document.getElementById('edit-site-id').value = site.id;
            document.getElementById('edit-site-name').value = site.name;
            document.getElementById('edit-site-bortle').value = String(site.bortle);
            document.getElementById('edit-site-coords').value = site.coords;
            document.getElementById('edit-site-bestfor').value = site.bestFor;
            document.getElementById('form-edit-site').removeAttribute('hidden');
          });
        });

        const query = (document.getElementById('search-records').value || '').toLowerCase();
        const typeLabels = {
          'deep-sky': 'Deep-Sky',
          'satellite': 'Satellite Pass',
          'light-pollution': 'Light Survey'
        };

        const filtered = records.filter(r => {
          const matchesType = activeFilterType === 'all' || r.type === activeFilterType;
          const matchesQuery = !query ||
            r.siteName.toLowerCase().includes(query) ||
            r.target.toLowerCase().includes(query) ||
            typeLabels[r.type].toLowerCase().includes(query);
          return matchesType && matchesQuery;
        });

        filtered.sort((a, b) => {
          if (activeRecordSort === 'date-asc') return a.date.localeCompare(b.date);
          if (activeRecordSort === 'score-desc') return b.score - a.score;
          if (activeRecordSort === 'score-asc') return a.score - b.score;
          if (activeRecordSort === 'site-asc') return a.siteName.localeCompare(b.siteName);
          return b.date.localeCompare(a.date);
        });

        const recBody = document.getElementById('records-table-body');
        recBody.innerHTML = filtered.map(r => `
          <tr class="hover:bg-surface-container-low transition-colors duration-state-change">
            <td class="px-gutter-md py-gutter-sm font-mono text-mono-md text-on-surface-variant tabular-nums">${r.date}</td>
            <td class="px-gutter-md py-gutter-sm font-title text-title-md text-on-surface">${r.siteName}</td>
            <td class="px-gutter-md py-gutter-sm">
              <span class="px-2 py-0.5 rounded-full bg-secondary-container text-on-secondary-container font-label text-label-sm">${typeLabels[r.type]}</span>
            </td>
            <td class="px-gutter-md py-gutter-sm font-body text-body-md text-on-surface">${r.target}</td>
            <td class="px-gutter-md py-gutter-sm font-mono text-mono-sm text-on-surface-variant tabular-nums">Cloud ${r.cloud}% · Moon ${r.moon}% · Trans ${r.transparency}/10</td>
            <td class="px-gutter-md py-gutter-sm font-mono text-mono-md text-primary tabular-nums">${r.score} / 100</td>
          </tr>
        `).join('');
      }

      // Compare Sites Column Header Sorting
      document.getElementById('btn-sort-bortle').addEventListener('click', () => {
        siteSortDir = (siteSortKey === 'bortle' && siteSortDir === 'asc') ? 'desc' : 'asc';
        siteSortKey = 'bortle';
        document.getElementById('th-sort-bortle').setAttribute('aria-sort', siteSortDir === 'asc' ? 'ascending' : 'descending');
        document.getElementById('th-sort-score').setAttribute('aria-sort', 'none');
        renderAllTables();
      });

      document.getElementById('btn-sort-score').addEventListener('click', () => {
        siteSortDir = (siteSortKey === 'score' && siteSortDir === 'desc') ? 'asc' : 'desc';
        siteSortKey = 'score';
        document.getElementById('th-sort-score').setAttribute('aria-sort', siteSortDir === 'asc' ? 'ascending' : 'descending');
        document.getElementById('th-sort-bortle').setAttribute('aria-sort', 'none');
        renderAllTables();
      });

      // Edit Site Form Submit & Cancel
      const formEditSite = document.getElementById('form-edit-site');
      document.getElementById('btn-cancel-edit-site').addEventListener('click', () => {
        formEditSite.setAttribute('hidden', '');
      });
      formEditSite.addEventListener('submit', e => {
        e.preventDefault();
        const id = document.getElementById('edit-site-id').value;
        const site = sites.find(s => s.id === id);
        if (!site) return;

        site.name = document.getElementById('edit-site-name').value.trim() || site.name;
        site.bortle = Math.max(1, Math.min(9, Number(document.getElementById('edit-site-bortle').value) || site.bortle));
        site.coords = document.getElementById('edit-site-coords').value.trim() || site.coords;
        site.bestFor = document.getElementById('edit-site-bestfor').value.trim() || site.bestFor;

        // Recalculate all affected records for this site immediately
        records.forEach(r => {
          if (r.siteId === site.id) {
            r.siteName = site.name;
            r.score = calculateScore(site.bortle, r.type, r.cloud, r.moon, r.transparency).score;
          }
        });
        try { localStorage.setItem(STORAGE_KEY, JSON.stringify(records)); } catch (err) {}
        saveSites();

        syncSiteDropdown();
        updateLiveScorer();
        formEditSite.setAttribute('hidden', '');
        renderAllTables();
      });

      // Search, Sort & Filter chips
      document.getElementById('search-records').addEventListener('input', renderAllTables);
      document.getElementById('sort-records').addEventListener('change', e => {
        activeRecordSort = e.target.value;
        renderAllTables();
      });
      document.querySelectorAll('.filter-chip').forEach(chip => {
        chip.addEventListener('click', () => {
          activeFilterType = chip.getAttribute('data-filter-type');
          document.querySelectorAll('.filter-chip').forEach(c => {
            const active = c === chip;
            c.className = active
              ? 'filter-chip px-gutter-md py-gutter-xs rounded-full bg-primary text-on-primary font-label text-label-md'
              : 'filter-chip px-gutter-md py-gutter-xs rounded-full bg-surface-container-lowest border border-outline-variant text-on-surface-variant hover:text-on-surface font-label text-label-md';
          });
          renderAllTables();
        });
      });

      // Add Site toggle & submit
      const formAddSite = document.getElementById('form-add-site');
      document.getElementById('btn-toggle-add-site').addEventListener('click', () => {
        if (formAddSite.hasAttribute('hidden')) formAddSite.removeAttribute('hidden');
        else formAddSite.setAttribute('hidden', '');
      });
      formAddSite.addEventListener('submit', e => {
        e.preventDefault();
        const name = document.getElementById('new-site-name').value.trim();
        const bortle = Math.max(1, Math.min(9, Number(document.getElementById('new-site-bortle').value) || 4));
        const coords = document.getElementById('new-site-coords').value.trim() || 'Coordinates pending';
        if (!name) return;

        const baseId = name.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '') || 'site';
        let id = baseId;
        let suffix = 2;
        while (sites.some(s => s.id === id)) {
          id = `${baseId}-${suffix++}`;
        }

        sites.push({
          id,
          name,
          bortle,
          coords,
          bestFor: bortle <= 3 ? 'Deep-Sky & Light Survey' : 'Satellite Pass'
        });
        saveSites();
        syncSiteDropdown();
        formAddSite.reset();
        formAddSite.setAttribute('hidden', '');
        renderAllTables();
      });

      // CSV Save / Load inline panel
      const csvDrawer = document.getElementById('csv-drawer');
      const csvText = document.getElementById('csv-textarea');

      function escapeCsvField(val) {
        const str = String(val ?? '');
        return /[",\r\n]/.test(str) ? `"${str.replace(/"/g, '""')}"` : str;
      }

      function parseCsvRow(line) {
        const fields = [];
        let current = '';
        let inQuotes = false;
        for (let i = 0; i < line.length; i++) {
          const ch = line[i];
          if (inQuotes) {
            if (ch === '"' && line[i + 1] === '"') {
              current += '"';
              i++;
            } else if (ch === '"') {
              inQuotes = false;
            } else {
              current += ch;
            }
          } else if (ch === '"') {
            inQuotes = true;
          } else if (ch === ',') {
            fields.push(current.trim());
            current = '';
          } else {
            current += ch;
          }
        }
        fields.push(current.trim());
        return fields;
      }

      function toCsv() {
        const header = 'date,siteName,type,target,cloud,moon,transparency,score';
        const rows = records.map(r => [
          r.date,
          escapeCsvField(r.siteName),
          r.type,
          escapeCsvField(r.target),
          r.cloud,
          r.moon,
          r.transparency,
          r.score
        ].join(','));
        return [header, ...rows].join('\n');
      }

      document.getElementById('btn-save-csv').addEventListener('click', () => {
        csvText.value = toCsv();
        csvDrawer.removeAttribute('hidden');
      });
      document.getElementById('btn-load-csv').addEventListener('click', () => {
        if (!csvText.value) csvText.value = toCsv();
        csvDrawer.removeAttribute('hidden');
      });
      document.getElementById('btn-close-csv').addEventListener('click', () => {
        csvDrawer.setAttribute('hidden', '');
      });
      document.getElementById('btn-apply-csv').addEventListener('click', () => {
        const validTypes = new Set(['deep-sky', 'satellite', 'light-pollution']);
        const lines = csvText.value.trim().split(/\r?\n/).slice(1).filter(l => l.trim());
        const parsed = lines.map((line, idx) => {
          const parts = parseCsvRow(line);
          if (parts.length < 8) return null;
          const siteName = parts[1];
          const matchedSite = sites.find(s => s.name === siteName) || sites[0];
          const rawType = parts[2];
          return {
            id: Date.now() + idx,
            date: parts[0],
            siteId: matchedSite.id,
            siteName,
            type: validTypes.has(rawType) ? rawType : 'deep-sky',
            target: parts[3],
            cloud: Number(parts[4]) || 0,
            moon: Number(parts[5]) || 0,
            transparency: Number(parts[6]) || 5,
            score: Number(parts[7]) || 50
          };
        }).filter(Boolean);

        const statusMsg = document.getElementById('csv-status-msg');
        if (parsed.length) {
          records = parsed;
          try { localStorage.setItem(STORAGE_KEY, JSON.stringify(records)); } catch (e) {}
          renderAllTables();
          statusMsg.textContent = `Imported ${parsed.length} observation record(s).`;
          csvDrawer.setAttribute('hidden', '');
        } else {
          statusMsg.textContent = 'No valid CSV rows found. Keep the header row and 8 columns per line.';
        }
      });

      document.getElementById('btn-reset-demo').addEventListener('click', () => {
        sites = defaultSites.map(s => ({ ...s }));
        records = defaultRecords.slice();
        try {
          localStorage.removeItem(STORAGE_KEY);
          localStorage.removeItem(SITES_STORAGE_KEY);
        } catch (e) {}
        syncSiteDropdown();
        updateLiveScorer();
        renderAllTables();
      });

      const javaSources = {
        ObservingSite: {
          role: 'Encapsulated Site Model · Validation & Coordinates',
          code: `import java.util.Objects;

public class ObservingSite {
    private String id;
    private String name;
    private int bortleClass;
    private double latitude;
    private double longitude;

    public ObservingSite(String id, String name, int bortleClass, double latitude, double longitude) {
        setId(id);
        setName(name);
        setBortleClass(bortleClass);
        setLatitude(latitude);
        setLongitude(longitude);
    }

    public String getId() { return id; }
    public void setId(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Site ID must not be null or blank.");
        this.id = id.trim();
    }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Site name must not be null or blank.");
        this.name = name.trim();
    }

    public int getBortleClass() { return bortleClass; }
    public void setBortleClass(int bortleClass) {
        if (bortleClass < 1 || bortleClass > 9) throw new IllegalArgumentException("Bortle class must be 1–9.");
        this.bortleClass = bortleClass;
    }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) {
        if (Double.isNaN(latitude) || latitude < -90.0 || latitude > 90.0) throw new IllegalArgumentException("Invalid latitude.");
        this.latitude = latitude;
    }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) {
        if (Double.isNaN(longitude) || longitude < -180.0 || longitude > 180.0) throw new IllegalArgumentException("Invalid longitude.");
        this.longitude = longitude;
    }

    @Override
    public String toString() {
        String latDir = latitude >= 0 ? "N" : "S";
        String lonDir = longitude >= 0 ? "E" : "W";
        return String.format("%s [%s] (Bortle %d | %.2f° %s, %.2f° %s)",
                name, id, bortleClass, Math.abs(latitude), latDir, Math.abs(longitude), lonDir);
    }
}`
        },
        SkyConditions: {
          role: 'Atmospheric & Lunar Conditions · Range Validation',
          code: `public class SkyConditions {
    private double cloudCoverPercent;
    private double moonIlluminationPercent;
    private int transparency;

    public SkyConditions(double cloudCoverPercent, double moonIlluminationPercent, int transparency) {
        setCloudCoverPercent(cloudCoverPercent);
        setMoonIlluminationPercent(moonIlluminationPercent);
        setTransparency(transparency);
    }

    public double getCloudCoverPercent() { return cloudCoverPercent; }
    public void setCloudCoverPercent(double cloudCoverPercent) {
        if (Double.isNaN(cloudCoverPercent) || cloudCoverPercent < 0.0 || cloudCoverPercent > 100.0)
            throw new IllegalArgumentException("Cloud cover must be 0.0–100.0.");
        this.cloudCoverPercent = cloudCoverPercent;
    }

    public double getMoonIlluminationPercent() { return moonIlluminationPercent; }
    public void setMoonIlluminationPercent(double moonIlluminationPercent) {
        if (Double.isNaN(moonIlluminationPercent) || moonIlluminationPercent < 0.0 || moonIlluminationPercent > 100.0)
            throw new IllegalArgumentException("Moon illumination must be 0.0–100.0.");
        this.moonIlluminationPercent = moonIlluminationPercent;
    }

    public int getTransparency() { return transparency; }
    public void setTransparency(int transparency) {
        if (transparency < 1 || transparency > 10)
            throw new IllegalArgumentException("Transparency must be 1–10.");
        this.transparency = transparency;
    }

    @Override
    public String toString() {
        return String.format("Clouds: %.1f%% | Moon: %.1f%% | Transparency: %d/10",
                cloudCoverPercent, moonIlluminationPercent, transparency);
    }
}`
        },
        ObservationSession: {
          role: 'Abstract Base Class · Polymorphic Scoring Contract',
          code: `import java.time.LocalDate;

public abstract class ObservationSession {
    private String sessionId;
    private LocalDate date;
    private ObservingSite site;
    private String targetObject;
    private SkyConditions conditions;

    protected ObservationSession(String sessionId, LocalDate date, ObservingSite site,
                                 String targetObject, SkyConditions conditions) {
        setSessionId(sessionId);
        setDate(date);
        setSite(site);
        setTargetObject(targetObject);
        setConditions(conditions);
    }

    public abstract double calculateScore();
    public abstract String getSessionType();
    public abstract String getScoreBreakdown();

    protected double clampScore(double rawScore) {
        if (Double.isNaN(rawScore)) return 0.0;
        return Math.max(0.0, Math.min(100.0, rawScore));
    }

    // Concrete subclasses: DeepSkySession, SatellitePassSession, LightPollutionSurvey
}`
        },
        ObservationManager: {
          role: 'Collections (ArrayList + HashMap) · Analytics & CSV I/O',
          code: `import java.util.*;

public class ObservationManager {
    private final ArrayList<ObservingSite> sites = new ArrayList<>();
    private final ArrayList<ObservationSession> logs = new ArrayList<>();
    private final HashMap<String, ObservingSite> siteById = new HashMap<>();

    public void registerSite(ObservingSite site) {
        if (site == null || siteById.containsKey(site.getId()))
            throw new IllegalArgumentException("Invalid or duplicate site.");
        sites.add(site);
        siteById.put(site.getId(), site);
    }

    public ObservingSite getSiteById(String id) { return siteById.get(id); }

    public double addSession(ObservationSession session) {
        logs.add(session);
        return session.calculateScore(); // Polymorphic dispatch
    }

    public List<ObservationSession> searchLogs(String keyword) { /* case-insensitive filter */ }
    public List<ObservationSession> filterByType(String type) { /* type filter */ }
    public List<ObservationSession> sortLogsByScoreDescending() { /* Comparator sort */ }
    public SiteComparisonResult compareSites() { /* ranks sites & returns top recommendation */ }
    public boolean saveSitesToCsv(String path) { /* java.io BufferedWriter */ }
    public int loadSitesFromCsv(String path) { /* java.io BufferedReader */ }
    public boolean saveLogsToCsv(String path) { /* java.io BufferedWriter */ }
    public int loadLogsFromCsv(String path) { /* reconstructs concrete subclasses */ }
}`
        },
        Main: {
          role: 'Console CLI Entry Point · Validated Scanner & Ethiopian Demo Sites',
          code: `import java.io.File;
import java.util.Scanner;

public class Main {
    private static final String SITES_CSV = "sites.csv";
    private static final String LOGS_CSV = "logs.csv";

    public static void main(String[] args) {
        ObservationManager manager = new ObservationManager();
        Scanner scanner = new Scanner(System.in);

        if (new File(SITES_CSV).exists()) {
            manager.loadSitesFromCsv(SITES_CSV);
            manager.loadLogsFromCsv(LOGS_CSV);
        } else {
            manager.registerSite(new ObservingSite("bale-mountains", "Bale Mountains Plateau", 2, 6.83, 39.73));
            manager.registerSite(new ObservingSite("entoto-eorc", "Entoto Observatory (EORC)", 4, 9.10, 38.76));
            manager.registerSite(new ObservingSite("sululta-plains", "Sululta Plains", 5, 9.18, 38.75));
            manager.registerSite(new ObservingSite("sit-rooftop", "SIT Campus Rooftop", 7, 8.88, 38.81));
        }

        // Menu: 1) Register Site, 2) View/Update Sites, 3) Log Observation,
        //       4) Compare & Rank Sites, 5) Search/Filter/Sort Logs, 6) Save & Load CSV, 0) Exit
    }
}`
        }
      };

      const javaCodeEl = document.querySelector('#java-source-code code');
      const javaRoleEl = document.getElementById('java-file-role');
      const javaTabs = document.querySelectorAll('.java-file-tab');

      function renderJavaTab(key) {
        const entry = javaSources[key];
        if (!entry || !javaCodeEl) return;
        javaCodeEl.textContent = entry.code;
        if (javaRoleEl) javaRoleEl.textContent = entry.role;
        javaTabs.forEach(btn => {
          const active = btn.dataset.javaTab === key;
          btn.setAttribute('aria-selected', active ? 'true' : 'false');
          btn.classList.toggle('border-primary', active);
          btn.classList.toggle('text-primary', active);
          btn.classList.toggle('bg-surface-container-lowest', active);
          btn.classList.toggle('rounded-t', active);
          btn.classList.toggle('border-transparent', !active);
          btn.classList.toggle('text-on-surface-variant', !active);
        });
      }

      javaTabs.forEach(btn => {
        btn.addEventListener('click', () => renderJavaTab(btn.dataset.javaTab));
      });
      renderJavaTab('ObservingSite');

      syncSiteDropdown();
      updateLiveScorer();
      renderAllTables();
    })();
  
