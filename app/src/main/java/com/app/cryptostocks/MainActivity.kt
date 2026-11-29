package com.app.cryptostocks

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#0B0E11")
        window.navigationBarColor = Color.parseColor("#12161C")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#0B0E11"))
        }

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
        }

        val navColors = ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf(-android.R.attr.state_checked)
            ),
            intArrayOf(
                Color.parseColor("#F0B90B"),
                Color.parseColor("#848E9C")
            )
        )

        val bottomNav = BottomNavigationView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(Color.parseColor("#12161C"))
            itemIconTintList = navColors
            itemTextColor = navColors
            menu.add(0, 1, 0, "Market").setIcon(android.R.drawable.ic_menu_compass)
            menu.add(0, 2, 1, "AI Signals").setIcon(android.R.drawable.ic_menu_search)
            menu.add(0, 3, 2, "Wallet & Bot").setIcon(android.R.drawable.ic_menu_manage)
            menu.add(0, 4, 3, "News").setIcon(android.R.drawable.ic_menu_info_details)
        }

        bottomNav.setOnItemSelectedListener { item ->
            val tabName = when (item.itemId) {
                1 -> "market"
                2 -> "signals"
                3 -> "wallet"
                else -> "news"
            }
            webView.evaluateJavascript("if(window.switchTab){switchTab('$tabName');}", null)
            true
        }

        root.addView(webView)
        root.addView(bottomNav)
        setContentView(root)

        loadCryptoProApp()
    }

    private fun loadCryptoProApp() {
        val html = """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          * { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
          body { font-family: -apple-system, BlinkMacSystemFont, sans-serif; background: #0B0E11; color: #EAECEF; margin: 0; padding: 14px 14px 24px; }
          .top-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
          .brand { font-size: 20px; font-weight: 800; color: #F0B90B; }
          .curr-btn { background: #1E2329; color: #F0B90B; border: 1px solid #2B3139; padding: 6px 11px; border-radius: 8px; font-size: 12px; font-weight: 700; }
          .glass-card { background: #161A1E; border: 1px solid #262C36; border-radius: 14px; padding: 13px; margin-bottom: 12px; }
          .metrics-row { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; margin-bottom: 12px; }
          .metric-box { background: #161A1E; border: 1px solid #252A32; border-radius: 11px; padding: 10px; }
          .m-lbl { font-size: 10px; color: #848E9C; font-weight: 700; }
          .m-val { font-size: 15px; font-weight: 800; margin-top: 3px; }
          .search-box { width: 100%; padding: 11px 14px; border-radius: 10px; border: 1px solid #2B3139; background: #161A1E; color: #fff; font-size: 14px; margin-bottom: 10px; }
          .pill-row { display: flex; gap: 6px; margin-bottom: 12px; overflow-x: auto; }
          .pill { background: #1E2329; color: #848E9C; border: 1px solid #2B3139; padding: 6px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; white-space: nowrap; }
          .pill.active { background: rgba(240,185,11,0.16); color: #F0B90B; border-color: #F0B90B; }
          .coin-row { background: #161A1E; border: 1px solid #222730; padding: 12px 13px; border-radius: 12px; margin-bottom: 8px; display: flex; justify-content: space-between; align-items: center; }
          .sym { font-weight: 700; font-size: 15px; display: flex; align-items: center; gap: 6px; }
          .whale-tag { background: rgba(240,185,11,0.18); color: #F0B90B; font-size: 9px; padding: 2px 5px; border-radius: 4px; font-weight: 800; }
          .sub { color: #848E9C; font-size: 11px; margin-top: 3px; }
          .pos { color: #0ECB81; font-weight: 700; font-size: 13px; }
          .neg { color: #F6465D; font-weight: 700; font-size: 13px; }
          .sec-hdr { color: #848E9C; font-size: 11px; font-weight: 700; margin: 14px 0 8px; text-transform: uppercase; }
          .btn-gold { background: #F0B90B; color: #0B0E11; border: none; padding: 11px; border-radius: 9px; font-weight: 800; font-size: 13px; width: 100%; }
          .btn-dark { background: #2B3139; color: #EAECEF; border: none; padding: 7px 12px; border-radius: 8px; font-weight: 600; font-size: 12px; }
          .btn-buy { background: #0ECB81; color: #0B0E11; border: none; padding: 11px; border-radius: 9px; font-weight: 800; width: 48%; }
          .btn-sell { background: #F6465D; color: #fff; border: none; padding: 11px; border-radius: 9px; font-weight: 800; width: 48%; }
          .in-row { display: flex; gap: 7px; margin-bottom: 8px; }
          .in-row input, .in-row select { flex: 1; padding: 10px; border-radius: 8px; border: 1px solid #2B3139; background: #0B0E11; color: #fff; font-size: 13px; }
          #detailModal { display: none; position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: #0B0E11; z-index: 999; overflow-y: auto; padding: 14px; }
          .sig-banner { padding: 13px; border-radius: 12px; margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center; }
          .sig-buy { background: rgba(14,203,129,0.14); border: 1px solid #0ECB81; color: #0ECB81; }
          .sig-sell { background: rgba(246,70,93,0.14); border: 1px solid #F6465D; color: #F6465D; }
          .sig-hold { background: rgba(240,185,11,0.14); border: 1px solid #F0B90B; color: #F0B90B; }
          .grid2 { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; margin-bottom: 10px; }
          .grid4 { display: grid; grid-template-columns: repeat(4, 1fr); gap: 6px; margin-bottom: 10px; }
          .tf-box { background: #161A1E; border: 1px solid #252A32; padding: 8px 4px; border-radius: 8px; text-align: center; }
          .range-bar { height: 6px; background: #2B3139; border-radius: 4px; margin-top: 6px; overflow: hidden; }
          .range-fill { height: 100%; background: linear-gradient(90deg, #F6465D, #F0B90B, #0ECB81); }
          .news-item { background: #161A1E; border: 1px solid #222730; padding: 12px; border-radius: 11px; margin-bottom: 8px; }
          .news-item a { color: #EAECEF; text-decoration: none; font-size: 13.5px; font-weight: 600; display: block; }
        </style>
        </head>
                <body>
          <div id="tab-market">
            <div class="top-bar"><div class="brand">CRYPTO TERMINAL PRO</div><button class="curr-btn" id="currToggle" onclick="toggleCurrency()">USD ($)</button></div>
            <div class="metrics-row">
              <div class="metric-box"><div class="m-lbl">FEAR &amp; GREED INDEX</div><div class="m-val" id="fngVal" style="color:#F0B90B;">Loading...</div></div>
              <div class="metric-box"><div class="m-lbl">ACTIVE PAIRS / INR</div><div class="m-val" id="marketMeta" style="color:#0ECB81;">--</div></div>
            </div>
            <input class="search-box" id="searchBox" placeholder="Search 400+ coins (BTC, SOL, PEPE, SUI...)" onkeyup="renderMarket()">
            <div class="pill-row">
              <div class="pill active" id="p-all" onclick="setFilter('all')">All Top Vol</div>
              <div class="pill" id="p-gainers" onclick="setFilter('gainers')">Top Gainers</div>
              <div class="pill" id="p-losers" onclick="setFilter('losers')">Dip / Losers</div>
              <div class="pill" id="p-whale" onclick="setFilter('whale')">Whale Spike</div>
            </div>
            <div id="coinList">Connecting to Binance Live Feed...</div>
          </div>

          <div id="tab-signals" style="display:none;">
            <div class="top-bar"><div class="brand">4-TF CONFLUENCE SCANNER</div><button class="btn-dark" onclick="runScanner()">Rescan</button></div>
            <div class="glass-card" style="font-size:12px;color:#B7BDC6;">Scans <b>15M, 1H, 4H &amp; 1D</b> timeframes for 3/4 or 4/4 alignment.</div>
            <div id="scannerList">Tap Rescan to scan top coins...</div>
          </div>

          <div id="tab-wallet" style="display:none;">
            <div class="top-bar"><div class="brand">PRO WALLET &amp; BOTS</div><button class="btn-dark" onclick="resetWallet()">Reset $10k</button></div>
            <div class="glass-card">
              <div style="font-size:11px;color:#848E9C;font-weight:700;">NET PORTFOLIO EQUITY</div>
              <div id="totalEquity" style="font-size:26px;font-weight:800;color:#0ECB81;margin:4px 0;">$10,000.00</div>
              <div style="display:flex;justify-content:space-between;font-size:12px;color:#B7BDC6;">
                <span>Free Cash: <b id="usdtBal">$10,000.00</b></span><span>In Coins: <b id="holdVal">$0.00</b></span>
              </div>
            </div>
            <div class="sec-hdr">SMART AUTO-BOT (LIMIT / TRAILING SL / DCA)</div>
            <div class="glass-card">
              <div class="in-row">
                <input id="botSym" placeholder="Coin (e.g. BTC)" style="text-transform:uppercase;">
                <select id="botType">
                  <option value="LIMIT_BUY">Limit Auto-Buy (&lt;= Price)</option>
                  <option value="LIMIT_SELL">Target Auto-Sell (&gt;= Price)</option>
                  <option value="TRAILING_SL">Trailing Stop-Loss (% Drop)</option>
                  <option value="DCA_BUY">Instant DCA Accumulate</option>
                </select>
              </div>
              <div class="in-row">
                <input id="botParam" type="number" step="any" placeholder="Target Price ($) OR Trail %">
                <input id="botAmount" type="number" step="any" placeholder="Amount ($ USDT)">
              </div>
              <button class="btn-gold" onclick="addSmartBot()">+ Deploy Auto-Bot Rule</button>
            </div>
            <div class="sec-hdr">ACTIVE BOTS &amp; TRAILING STOPS</div><div id="rulesList"></div>
            <div class="sec-hdr">MY HOLDINGS</div><div id="holdingsList"></div>
            <div class="sec-hdr">POSITION SIZE &amp; RISK CALCULATOR</div>
            <div class="glass-card">
              <div class="in-row">
                <input id="rcRisk" type="number" value="2" placeholder="Risk %">
                <input id="rcEntry" type="number" step="any" placeholder="Entry ($)">
                <input id="rcSL" type="number" step="any" placeholder="Stop Loss ($)">
              </div>
              <button class="btn-dark" style="width:100%;" onclick="calcPositionSize()">Calculate Exact Position Size</button>
              <div id="rcResult" style="margin-top:8px;font-size:12.5px;color:#F0B90B;font-weight:600;"></div>
            </div>
            <div class="sec-hdr">TRADE EXECUTION LOG</div><div id="historyList"></div>
          </div>

          <div id="tab-news" style="display:none;">
            <div class="top-bar"><div class="brand">LIVE CRYPTO WIRE</div><button class="btn-dark" onclick="loadNews()">Refresh</button></div>
            <div id="newsList">Fetching global crypto headlines...</div>
          </div>

          <div id="detailModal">
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;">
              <button class="btn-dark" onclick="closeDetail()">Back</button>
              <span id="dFunding" style="color:#F0B90B;font-size:11px;font-weight:700;">Funding: --</span>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:baseline;margin-bottom:10px;">
              <div><h2 id="dTitle" style="margin:0;font-size:21px;">BTC/USDT</h2><div id="dVol" style="color:#848E9C;font-size:11px;">24h Vol: --</div></div>
              <div id="dPrice" style="font-size:21px;font-weight:800;">$0.00</div>
            </div>
            <div id="dBanner" class="sig-banner sig-hold">
              <div><div style="font-size:10px;opacity:0.85;">MULTI-TF SIGNAL</div><div id="dVerdict" style="font-size:18px;font-weight:800;">ANALYZING...</div></div>
              <div style="text-align:right;"><div style="font-size:10px;opacity:0.85;">1H RSI / EMA-20</div><div id="dIndicators" style="font-size:12px;font-weight:700;">--</div></div>
            </div>
            <div class="grid4">
              <div class="tf-box"><div class="m-lbl">15M</div><div id="tf15m" style="font-size:12px;font-weight:700;margin-top:3px;">--</div></div>
              <div class="tf-box"><div class="m-lbl">1H</div><div id="tf1h" style="font-size:12px;font-weight:700;margin-top:3px;">--</div></div>
              <div class="tf-box"><div class="m-lbl">4H</div><div id="tf4h" style="font-size:12px;font-weight:700;margin-top:3px;">--</div></div>
              <div class="tf-box"><div class="m-lbl">1D</div><div id="tf1d" style="font-size:12px;font-weight:700;margin-top:3px;">--</div></div>
            </div>
            <div class="grid2">
              <div class="metric-box"><div class="m-lbl">WEEKLY (7D) LOW / HIGH</div><div id="dWeekRange" style="font-size:12px;font-weight:700;margin-top:4px;">--</div><div class="range-bar"><div id="dWeekBar" class="range-fill" style="width:50%;"></div></div></div>
              <div class="metric-box"><div class="m-lbl">MONTHLY (30D) LOW / HIGH</div><div id="dMonthRange" style="font-size:12px;font-weight:700;margin-top:4px;">--</div><div class="range-bar"><div id="dMonthBar" class="range-fill" style="width:50%;"></div></div></div>
            </div>
            <div class="grid2">
              <div class="metric-box"><div class="m-lbl">RECOMMENDED ENTRY</div><div id="dEntry" style="font-size:15px;font-weight:800;margin-top:3px;">--</div></div>
              <div class="metric-box"><div class="m-lbl">STOP LOSS (SL)</div><div id="dSL" style="font-size:15px;font-weight:800;color:#F6465D;margin-top:3px;">--</div></div>
              <div class="metric-box"><div class="m-lbl">EXIT TARGET 1</div><div id="dT1" style="font-size:15px;font-weight:800;color:#0ECB81;margin-top:3px;">--</div></div>
              <div class="metric-box"><div class="m-lbl">EXIT TARGET 2</div><div id="dT2" style="font-size:15px;font-weight:800;color:#0ECB81;margin-top:3px;">--</div></div>
            </div>
            <div class="glass-card">
              <div style="font-size:11px;color:#848E9C;margin-bottom:8px;font-weight:700;">INSTANT PAPER EXECUTION ($250 USDT)</div>
              <div style="display:flex;justify-content:space-between;">
                <button class="btn-buy" onclick="instantTrade('BUY', 250)">BUY $250</button>
                <button class="btn-sell" onclick="instantTrade('SELL', 250)">SELL $250</button>
              </div>
            </div>
            <div id="tvContainer" style="height:280px;border-radius:12px;overflow:hidden;margin-bottom:14px;"></div>
          </div>
                    <script src="https://s3.tradingview.com/tv.js"></script>
          <script>
            var allCoins = [], priceMap = {}, activeFilter = 'all', useINR = false, inrRate = 84.5, selectedSym = 'BTC';
            var wallet = JSON.parse(localStorage.getItem('crypto_pro_wallet_v2')) || { usdt: 10000, holdings: {}, rules: [], history: [] };

            function saveWallet() { localStorage.setItem('crypto_pro_wallet_v2', JSON.stringify(wallet)); renderWalletUI(); }
            function resetWallet() { wallet = { usdt: 10000, holdings: {}, rules: [], history: [] }; saveWallet(); }
            window.switchTab = function(name) {
              closeDetail();
              ['market', 'signals', 'wallet', 'news'].forEach(function(t) { document.getElementById('tab-' + t).style.display = (t === name) ? 'block' : 'none'; });
              if (name === 'signals') runScanner();
              if (name === 'wallet') renderWalletUI();
            };
            function toggleCurrency() { useINR = !useINR; document.getElementById('currToggle').innerText = useINR ? 'INR (₹)' : 'USD ($)'; renderMarket(); renderWalletUI(); }
            function fmt(usdVal) {
              if (!usdVal && usdVal !== 0) return useINR ? '₹0.00' : '$0.00';
              var v = useINR ? usdVal * inrRate : usdVal, sym = useINR ? '₹' : '$';
              if (v >= 1000) return sym + v.toLocaleString('en-US', {maximumFractionDigits: 2});
              if (v >= 1) return sym + v.toFixed(3);
              if (v >= 0.01) return sym + v.toFixed(5);
              return sym + v.toFixed(7);
            }
            function setFilter(f) {
              activeFilter = f;
              ['all', 'gainers', 'losers', 'whale'].forEach(function(id) { document.getElementById('p-' + id).className = (id === f) ? 'pill active' : 'pill'; });
              renderMarket();
            }
            async function loadIndicatorsTop() {
              try {
                var res = await fetch('https://api.alternative.me/fng/');
                var d = (await res.json()).data[0];
                document.getElementById('fngVal').style.color = d.value >= 60 ? '#0ECB81' : (d.value <= 35 ? '#F6465D' : '#F0B90B');
                document.getElementById('fngVal').innerText = d.value + '/100 (' + d.value_classification + ')';
              } catch (e) { document.getElementById('fngVal').innerText = 'Neutral (50)'; }
            }
            async function loadAllCoins() {
              try {
                var data = await (await fetch('https://data-api.binance.vision/api/v3/ticker/24hr')).json();
                var usdtPairs = data.filter(function(item) { return item.symbol.endsWith('USDT') && !item.symbol.includes('UPUSDT') && !item.symbol.includes('DOWNUSDT') && parseFloat(item.quoteVolume) > 400000; });
                usdtPairs.sort(function(a, b) { return parseFloat(b.quoteVolume) - parseFloat(a.quoteVolume); });
                allCoins = usdtPairs.map(function(item) {
                  var sym = item.symbol.replace('USDT', ''), vol = parseFloat(item.quoteVolume), chg = parseFloat(item.priceChangePercent);
                  var info = { sym: sym, price: parseFloat(item.lastPrice), change: chg, vol: vol, whale: (vol > 45000000 && Math.abs(chg) > 4.5) };
                  priceMap[sym] = info; return info;
                });
                document.getElementById('marketMeta').innerText = allCoins.length + ' Coins | ₹' + inrRate;
                renderMarket(); checkAutoBots(); renderWalletUI();
              } catch (e) { document.getElementById('coinList').innerHTML = '<div class="glass-card">Network error loading Binance feed.</div>'; }
            }
            function renderMarket() {
              var q = document.getElementById('searchBox').value.trim().toUpperCase(), list = allCoins.slice();
              if (q) { list = list.filter(function(c) { return c.sym.indexOf(q) !== -1; }); }
              else {
                if (activeFilter === 'gainers') list.sort(function(a, b) { return b.change - a.change; });
                if (activeFilter === 'losers') list.sort(function(a, b) { return a.change - b.change; });
                if (activeFilter === 'whale') list = list.filter(function(c) { return c.whale; });
                list = list.slice(0, 75);
              }
              document.getElementById('coinList').innerHTML = list.map(function(c) {
                var cls = c.change >= 0 ? 'pos' : 'neg', sign = c.change >= 0 ? '+' : '', badge = c.whale ? '<span class="whale-tag">WHALE VOL</span>' : '';
                return '<div class="coin-row" onclick="openCoin(\'' + c.sym + '\')"><div><div class="sym">' + c.sym + '/USDT ' + badge + '</div><div class="sub">24h Vol: $' + (c.vol / 1000000).toFixed(1) + 'M • Tap for 4-TF &amp; 7D/30D</div></div><div style="text-align:right;"><div class="sym" style="justify-content:flex-end;">' + fmt(c.price) + '</div><div class="' + cls + '">' + sign + c.change.toFixed(2) + '%</div></div></div>';
              }).join('');
            }
            function calcRSI(closes, period) {
              if (closes.length <= period) return 50;
              var gains = 0, losses = 0;
              for (var i = closes.length - period; i < closes.length; i++) { var diff = closes[i] - closes[i - 1]; if (diff >= 0) gains += diff; else losses -= diff; }
              return losses === 0 ? 100 : 100 - (100 / (1 + ((gains / period) / (losses / period))));
            }
            async function getTFBias(sym, interval) {
              var klines = await (await fetch('https://data-api.binance.vision/api/v3/klines?symbol=' + sym + 'USDT&interval=' + interval + '&limit=30')).json();
              var closes = klines.map(function(k) { return parseFloat(k[4]); }), cur = closes[closes.length - 1], sum = 0;
              for (var i = closes.length - 20; i < closes.length; i++) sum += closes[i];
              var ema20 = sum / 20, rsi = calcRSI(closes, 14);
              return { bull: (cur > ema20 && rsi > 48), rsi: rsi, ema20: ema20, cur: cur, klines: klines };
            }
            async function runScanner() {
              var box = document.getElementById('scannerList');
              box.innerHTML = '<div class="glass-card">Scanning top coins across 15M, 1H, 4H &amp; 1D...</div>';
              var targets = ['BTC', 'ETH', 'SOL', 'XRP', 'BNB', 'SUI', 'DOGE', 'AVAX', 'LINK', 'ADA'], html = '';
              for (var idx = 0; idx < targets.length; idx++) {
                var sym = targets[idx];
                try {
                  var r = await Promise.all([getTFBias(sym, '15m'), getTFBias(sym, '1h'), getTFBias(sym, '4h'), getTFBias(sym, '1d')]);
                  var b = r.filter(function(x) { return x.bull; }).length;
                  var sig = b >= 3 ? 'STRONG BUY (' + b + '/4)' : (b <= 1 ? 'BEARISH (' + (4 - b) + '/4)' : 'NEUTRAL (2/4)');
                  var col = b >= 3 ? '#0ECB81' : (b <= 1 ? '#F6465D' : '#F0B90B');
                  html += '<div class="coin-row" onclick="openCoin(\'' + sym + '\')"><div><div class="sym">' + sym + '/USDT <span style="font-size:12px;color:#848E9C;">' + (priceMap[sym] ? fmt(priceMap[sym].price) : '--') + '</span></div><div class="sub">15M:' + (r[0].bull?'↑':'↓') + ' | 1H:' + (r[1].bull?'↑':'↓') + ' | 4H:' + (r[2].bull?'↑':'↓') + ' | 1D:' + (r[3].bull?'↑':'↓') + '</div></div><div style="text-align:right;color:' + col + ';font-weight:800;font-size:12px;">' + sig + '</div></div>';
                } catch (e) {}
              }
              box.innerHTML = html || '<div class="glass-card">Scanner unavailable right now.</div>';
            }
            async function openCoin(sym) {
              selectedSym = sym; document.getElementById('detailModal').style.display = 'block'; window.scrollTo(0, 0);
              var info = priceMap[sym] || { price: 0, vol: 0 };
              document.getElementById('dTitle').innerText = sym + ' / USDT'; document.getElementById('dPrice').innerText = fmt(info.price);
              document.getElementById('dVol').innerText = '24h Vol: $' + (info.vol / 1000000).toFixed(2) + 'M'; document.getElementById('dVerdict').innerText = 'SCANNING 4-TF...';
              document.getElementById('tvContainer').innerHTML = '';
              new TradingView.widget({ "autosize": true, "symbol": "BINANCE:" + sym + "USDT", "interval": "60", "timezone": "Asia/Kolkata", "theme": "dark", "style": "1", "container_id": "tvContainer" });
              fetch('https://fapi.binance.com/fapi/v1/premiumIndex?symbol=' + sym + 'USDT').then(function(r) { return r.json(); }).then(function(f) {
                document.getElementById('dFunding').innerText = (f && f.lastFundingRate) ? 'Funding: ' + (parseFloat(f.lastFundingRate) * 100).toFixed(4) + '%' : 'Spot Pair';
              }).catch(function() { document.getElementById('dFunding').innerText = 'Spot Pair'; });
              try {
                var tfs = await Promise.all([getTFBias(sym, '15m'), getTFBias(sym, '1h'), getTFBias(sym, '4h'), getTFBias(sym, '1d')]);
                var labels = ['tf15m', 'tf1h', 'tf4h', 'tf1d'], bullCount = 0;
                tfs.forEach(function(t, i) { if (t.bull) bullCount++; var el = document.getElementById(labels[i]); el.style.color = t.bull ? '#0ECB81' : '#F6465D'; el.innerText = (t.bull ? 'BULL ' : 'BEAR ') + '(' + t.rsi.toFixed(0) + ')'; });
                var dKlines = tfs[3].klines, mHigh = -Infinity, mLow = Infinity, wHigh = -Infinity, wLow = Infinity;
                dKlines.forEach(function(k, idx) { var h = parseFloat(k[2]), l = parseFloat(k[3]); if (h > mHigh) mHigh = h; if (l < mLow) mLow = l; if (idx >= dKlines.length - 7) { if (h > wHigh) wHigh = h; if (l < wLow) wLow = l; } });
                var cur = info.price || tfs[1].cur;
                document.getElementById('dWeekRange').innerText = fmt(wLow) + ' - ' + fmt(wHigh);
                document.getElementById('dWeekBar').style.width = (wHigh > wLow ? Math.min(100, Math.max(5, ((cur - wLow) / (wHigh - wLow)) * 100)) : 50) + '%';
                document.getElementById('dMonthRange').innerText = fmt(mLow) + ' - ' + fmt(mHigh);
                document.getElementById('dMonthBar').style.width = (mHigh > mLow ? Math.min(100, Math.max(5, ((cur - mLow) / (mHigh - mLow)) * 100)) : 50) + '%';
                var hKlines = tfs[1].klines, atrSum = 0;
                for (var i = hKlines.length - 14; i < hKlines.length; i++) atrSum += (parseFloat(hKlines[i][2]) - parseFloat(hKlines[i][3]));
                var atr = atrSum / 14, rsi1h = tfs[1].rsi, ema1h = tfs[1].ema20;
                var verdict = 'HOLD / CONSOLIDATING', bClass = 'sig-banner sig-hold', entry = cur, sl = cur - 1.5 * atr, t1 = cur + 2.0 * atr, t2 = cur + 3.5 * atr;
                if (bullCount >= 3 || rsi1h <= 34) { verdict = 'STRONG BUY (' + bullCount + '/4 TF)'; bClass = 'sig-banner sig-buy'; }
                else if (bullCount <= 1 && rsi1h >= 65) { verdict = 'SELL / BOOK PROFIT'; bClass = 'sig-banner sig-sell'; sl = cur + 1.2 * atr; t1 = ema1h; t2 = ema1h - 1.5 * atr; }
                document.getElementById('dBanner').className = bClass; document.getElementById('dVerdict').innerText = verdict;
                document.getElementById('dIndicators').innerText = 'RSI: ' + rsi1h.toFixed(1) + ' | EMA: ' + fmt(ema1h);
                document.getElementById('dEntry').innerText = fmt(entry); document.getElementById('dSL').innerText = fmt(sl);
                document.getElementById('dT1').innerText = fmt(t1); document.getElementById('dT2').innerText = fmt(t2);
              } catch (e) { document.getElementById('dVerdict').innerText = 'DATA ERROR'; }
            }
            function closeDetail() { document.getElementById('detailModal').style.display = 'none'; }
            function executeTrade(side, sym, usdtAmt, source) {
              var info = priceMap[sym]; if (!info || !info.price) return false; var price = info.price;
              if (side === 'BUY') { if (wallet.usdt < usdtAmt) return false; wallet.usdt -= usdtAmt; wallet.holdings[sym] = (wallet.holdings[sym] || 0) + (usdtAmt / price); }
              else { var ownedQty = wallet.holdings[sym] || 0, ownedVal = ownedQty * price; if (ownedVal < 1) return false; var sellVal = Math.min(usdtAmt, ownedVal); wallet.holdings[sym] = ownedQty - (sellVal / price); if (wallet.holdings[sym] * price < 0.5) delete wallet.holdings[sym]; wallet.usdt += sellVal; }
              wallet.history.unshift({ time: new Date().toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'}), side: side, sym: sym, price: price, amt: usdtAmt, source: source });
              saveWallet(); return true;
            }
            function instantTrade(side, amt) { alert(executeTrade(side, selectedSym, amt, 'Instant') ? (side + ' $' + amt + ' of ' + selectedSym + ' executed!') : 'Insufficient balance or holdings.'); }
            function addSmartBot() {
              var sym = document.getElementById('botSym').value.trim().toUpperCase(), type = document.getElementById('botType').value, param = parseFloat(document.getElementById('botParam').value), amount = parseFloat(document.getElementById('botAmount').value);
              if (!sym || !priceMap[sym] || !amount) { alert('Enter valid coin symbol and USDT amount.'); return; }
              if (type === 'DCA_BUY') { alert(executeTrade('BUY', sym, amount, 'DCA-Bot') ? 'DCA Buy executed!' : 'Insufficient USDT.'); return; }
              if (!param) { alert('Enter target price or trailing %'); return; }
              wallet.rules.push({ id: Date.now(), sym: sym, type: type, param: param, amount: amount, peakPrice: priceMap[sym].price });
              document.getElementById('botSym').value = ''; document.getElementById('botParam').value = ''; document.getElementById('botAmount').value = '';
              saveWallet(); checkAutoBots();
            }
            function deleteRule(id) { wallet.rules = wallet.rules.filter(function(r) { return r.id !== id; }); saveWallet(); }
            function checkAutoBots() {
              var remaining = [], changed = false;
              wallet.rules.forEach(function(r) {
                var info = priceMap[r.sym]; if (!info) { remaining.push(r); return; } var p = info.price;
                if (r.type === 'LIMIT_BUY' && p <= r.param) { executeTrade('BUY', r.sym, r.amount, 'Limit-Bot'); changed = true; }
                else if (r.type === 'LIMIT_SELL' && p >= r.param) { executeTrade('SELL', r.sym, r.amount, 'Target-Bot'); changed = true; }
                else if (r.type === 'TRAILING_SL') {
                  if (p > r.peakPrice) { r.peakPrice = p; changed = true; }
                  if (p <= r.peakPrice * (1 - (r.param / 100))) { executeTrade('SELL', r.sym, r.amount, 'Trailing-SL'); changed = true; }
                  else remaining.push(r);
                } else remaining.push(r);
              });
              if (changed || remaining.length !== wallet.rules.length) { wallet.rules = remaining; saveWallet(); }
            }
            function calcPositionSize() {
              var riskPct = parseFloat(document.getElementById('rcRisk').value), entry = parseFloat(document.getElementById('rcEntry').value), sl = parseFloat(document.getElementById('rcSL').value);
              if (!riskPct || !entry || !sl || entry === sl) { document.getElementById('rcResult').innerText = 'Enter valid Risk %, Entry & Stop Loss.'; return; }
              var riskUsd = wallet.usdt * (riskPct / 100), qty = riskUsd / Math.abs(entry - sl);
              document.getElementById('rcResult').innerText = 'Max Risk: $' + riskUsd.toFixed(2) + ' | Buy Qty: ' + qty.toFixed(4) + ' coins ($' + (qty * entry).toFixed(2) + ')';
            }
            function renderWalletUI() {
              var holdVal = 0, holdHtml = '';
              Object.keys(wallet.holdings).forEach(function(sym) {
                var qty = wallet.holdings[sym], p = priceMap[sym] ? priceMap[sym].price : 0, val = qty * p; holdVal += val;
                holdHtml += '<div class="coin-row" onclick="openCoin(\'' + sym + '\')"><div><div class="sym">' + sym + '</div><div class="sub">Qty: ' + qty.toFixed(5) + '</div></div><div style="text-align:right;"><div class="sym">' + fmt(val) + '</div><div class="sub">@ ' + fmt(p) + '</div></div></div>';
              });
              document.getElementById('usdtBal').innerText = fmt(wallet.usdt); document.getElementById('holdVal').innerText = fmt(holdVal); document.getElementById('totalEquity').innerText = fmt(wallet.usdt + holdVal);
              document.getElementById('holdingsList').innerHTML = holdHtml || '<div class="glass-card" style="font-size:12px;color:#848E9C;">No active holdings.</div>';
              document.getElementById('rulesList').innerHTML = wallet.rules.length ? wallet.rules.map(function(r) {
                var desc = r.type === 'TRAILING_SL' ? 'Trail ' + r.param + '% below peak ($' + r.peakPrice.toFixed(2) + ')' : r.type + ' @ $' + r.param;
                return '<div class="coin-row"><div><div class="sym">' + r.sym + ' ($' + r.amount + ')</div><div class="sub">' + desc + '</div></div><button class="btn-dark" onclick="deleteRule(' + r.id + ')">Stop</button></div>';
              }).join('') : '<div class="glass-card" style="font-size:12px;color:#848E9C;">No active bots running.</div>';
              document.getElementById('historyList').innerHTML = wallet.history.length ? wallet.history.slice(0, 12).map(function(h) {
                var cls = h.side === 'BUY' ? 'pos' : 'neg';
                return '<div class="coin-row"><div><div class="sym">' + h.side + ' ' + h.sym + ' <span class="whale-tag">' + h.source + '</span></div><div class="sub">' + h.time + ' @ $' + h.price + '</div></div><div class="' + cls + '">$' + h.amt.toFixed(2) + '</div></div>';
              }).join('') : '<div class="glass-card" style="font-size:12px;color:#848E9C;">No trades executed yet.</div>';
            }
            async function loadNews() {
              try {
                var data = await (await fetch('https://api.rss2json.com/v1/api.json?rss_url=' + encodeURIComponent('https://cointelegraph.com/rss'))).json();
                document.getElementById('newsList').innerHTML = (data.items || []).slice(0, 12).map(function(n) {
                  return '<div class="news-item"><a href="' + n.link + '">' + n.title + '</a><div class="sub" style="color:#F0B90B;margin-top:5px;">Cointelegraph • ' + n.pubDate.split(' ')[0] + '</div></div>';
                }).join('');
              } catch (e) { document.getElementById('newsList').innerHTML = '<div class="glass-card">News feed unavailable right now.</div>'; }
            }
            loadIndicatorsTop(); loadAllCoins(); loadNews(); setInterval(loadAllCoins, 12000);
          </script>
        </body>
        </html>
        """.trimIndent()
        webView.loadDataWithBaseURL("https://tradingview.com", html, "text/html", "UTF-8", null)
    }
}
