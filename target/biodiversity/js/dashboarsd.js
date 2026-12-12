(function () {
	'use strict';
	var charts = {};
	var sources = { budget: 'budgetJson', status: 'statusJson' };

	function read(id) {
		var el = document.getElementById(id);
		return el && el.textContent ? JSON.parse(el.textContent) : null;
	}
	function config(key, type) {
		if (sources[key]) {
			var c = read(sources[key]);
			if (key === 'budget') {
				c.type = type === 'line' ? 'line' : 'bar';
				c.options.scales = { x: { stacked: type === 'stacked' }, y: { stacked: type === 'stacked', beginAtZero: true } };
			} else {
				c.type = type;
				if (type !== 'doughnut') { delete c.options.cutout; }
				if (type === 'bar') { c.options.indexAxis = 'y'; c.options.plugins.legend.display = false; }
				c.options.onClick = function (e, els, chart) { if (els.length) { filter(chart.data.labels[els[0].index]); } };
			}
			return c;
		}
		var institution = key === 'institution';
		return {
			type: type,
			data: {
				labels: read(institution ? 'instLabels' : 'targetLabels') || [],
				datasets: institution ? read('instData') || [] : [{ label: 'Nº de metas', data: read('targetData') || [], backgroundColor: '#ea580c', borderColor: '#ea580c' }]
			},
			options: { maintainAspectRatio: false, plugins: {}, scales: { y: { beginAtZero: true, ticks: { precision: 0 } } } }
		};
	}
	function render(card) {
		var key = card.getAttribute('data-chart');
		if (charts[key]) { charts[key].destroy(); delete charts[key]; }
		try {
			var c = config(key, card.querySelector('.chart-type').value);
			var has = c.data.datasets.some(function (d) { return d.data.some(function (v) { return v > 0; }); });
			card.querySelector('.chart-empty').classList.toggle('is-visible', !has);
			if (!has) { return; }
			var show = card.querySelector('.chart-values').checked && window.ChartDataLabels;
			c.options.plugins = c.options.plugins || {};
			c.options.plugins.datalabels = { display: !!show, color: '#111827' };
			c.plugins = show ? [ChartDataLabels] : [];
			charts[key] = new Chart(card.querySelector('canvas'), c);
		} catch (err) { console.warn('Dashboard', key, err); }
	}
	function pills() {
		var rules = [['is-done', /conclu|execut/], ['is-ongoing', /curso/], ['is-planned', /plan/], ['is-late', /atras/]];
		document.querySelectorAll('.status-pill').forEach(function (el) {
			var rule = rules.find(function (r) { return r[1].test(el.textContent.toLowerCase()); });
			if (rule) { el.classList.add(rule[0]); }
		});
	}
	function filter(text) {
		var input = document.querySelector('input.dash-search');
		input.value = text;
		PF('activitiesTable').filter();
	}
	function all() { document.querySelectorAll('[data-chart]').forEach(render); pills(); }

	document.addEventListener('click', function (e) {
		var chip = e.target.closest('.status-chips .chip');
		if (chip) { filter(chip.getAttribute('data-filter')); }
	});
	document.addEventListener('change', function (e) {
		var card = e.target.closest('[data-chart]');
		if (card) { render(card); }
	});
	$(function () { all(); });
	$(document).on('pfAjaxComplete', function (e, xhr, settings) {
		var id = String(settings.source && (settings.source.id || settings.source));
		if (id.indexOf('yearForm') === 0) { all(); } else { pills(); }
	});
})();
