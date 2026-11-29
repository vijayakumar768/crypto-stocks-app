package com.app.cryptostocks

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var bottomNav: BottomNavigationView
    private val channelId = "crypto_pump_alerts"
    private var notifId = 100

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#0B0E11")
        window.navigationBarColor = Color.parseColor("#12161C")

        createNotificationChannel()
        requestNotificationPermission()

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
            addJavascriptInterface(AndroidBridge(), "AndroidBridge")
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

        bottomNav = BottomNavigationView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(Color.parseColor("#12161C"))
            itemIconTintList = navColors
            itemTextColor = navColors
            menu.add(0, 1, 0, "Market").setIcon(android.R.drawable.ic_menu_compass)
            menu.add(0, 2, 1, "Signals").setIcon(android.R.drawable.ic_menu_sort_by_size)
            menu.add(0, 3, 2, "Pump.fun").setIcon(android.R.drawable.ic_menu_view)
        }

        bottomNav.setOnItemSelectedListener { item ->
            val tabName = when (item.itemId) {
                1 -> "market"
                2 -> "signals"
                else -> "pump"
            }
            webView.evaluateJavascript("if(window.switchTab){window.switchTab('$tabName');}", null)
            true
        }

        root.addView(webView)
        root.addView(bottomNav)
        setContentView(root)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                webView.evaluateJavascript("window.handleAndroidBack ? window.handleAndroidBack() : 'EXIT'") { result ->
                    val clean = result?.replace("\"", "") ?: "EXIT"
                    if (clean == "TAB_MARKET") {
                        bottomNav.selectedItemId = 1
                    } else if (clean == "EXIT") {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })

        loadTerminalHtml()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Crypto & Pump.fun Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "BUY setups, sudden pumps/dumps, volume spikes, and Pump.fun alerts"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun sendNotification(title: String, body: String) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val builder = NotificationCompat.Builder(this@MainActivity, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
            manager.notify(notifId++, builder.build())
        }

        @JavascriptInterface
        fun copyText(text: String) {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("MintAddress", text))
            runOnUiThread {
                Toast.makeText(this@MainActivity, "Mint address copied!", Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun openExternalUrl(url: String) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (_: Exception) {
            }
        }
    }
        private fun loadTerminalHtml() {
        val html = """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          * { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
          body { font-family: -apple-system, BlinkMacSystemFont, sans-serif; background: #0B0E11; color: #EAECEF; margin: 0; padding: 14px 14px 24px; }
          .top-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
          .brand { font-size: 19px; font-weight: 800; color: #F0B90B; }
          .brand-pump { font-size: 19px; font-weight: 800; color: #0ECB81; }
          .pill-btn { background: #1E2329; color: #EAECEF; border: 1px solid #2B3139; padding: 6px 11px; border-radius: 8px; font-size: 11px; font-weight: 700; }
          .pill-btn.on { border-color: #0ECB81; color: #0ECB81; background: rgba(14,203,129,0.12); }
          .search-box { width: 100%; padding: 11px 14px; border-radius: 10px; border: 1px solid #2B3139; background: #161A1E; color: #fff; font-size: 14px; margin-bottom: 10px; outline: none; }
          .search-box:focus { border-color: #F0B90B; }
          .pill-row { display: flex; gap: 6px; margin-bottom: 12px; overflow-x: auto; }
          .pill { background: #1E2329; color: #848E9C; border: 1px solid #2B3139; padding: 6px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; white-space: nowrap; }
          .pill.active { background: rgba(240,185,11,0.16); color: #F0B90B; border-color: #F0B90B; }
          .pill.active-green { background: rgba(14,203,129,0.16); color: #0ECB81; border-color: #0ECB81; }
          .card { background: #161A1E; border: 1px solid #222730; padding: 12px 13px; border-radius: 12px; margin-bottom: 8px; }
          .row-flex { display: flex; justify-content: space-between; align-items: center; }
          .sym { font-weight: 700; font-size: 15px; display: flex; align-items: center; gap: 6px; }
          .tag { font-size: 9.5px; padding: 2px 6px; border-radius: 4px; font-weight: 800; }
          .tag-gold { background: rgba(240,185,11,0.18); color: #F0B90B; }
          .tag-green { background: rgba(14,203,129,0.18); color: #0ECB81; }
          .tag-red { background: rgba(246,70,93,0.18); color: #F6465D; }
          .sub { color: #848E9C; font-size: 11px; margin-top: 3px; }
          .pos { color: #0ECB81; font-weight: 700; font-size: 13px; }
          .neg { color: #F6465D; font-weight: 700; font-size: 13px; }
          .star { font-size: 18px; color: #5E6673; padding: 2px 6px; }
          .star.fav { color: #F0B90B; }
          .modal { display: none; position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: #0B0E11; z-index: 999; overflow-y: auto; padding: 14px; }
          .sig-banner { padding: 13px; border-radius: 12px; margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center; }
          .sig-buy { background: rgba(14,203,129,0.14); border: 1px solid #0ECB81; color: #0ECB81; }
          .sig-sell { background: rgba(246,70,93,0.14); border: 1px solid #F6465D; color: #F6465D; }
          .sig-hold { background: rgba(240,185,11,0.14); border: 1px solid #F0B90B; color: #F0B90B; }
          .grid2 { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; margin-bottom: 10px; }
          .grid4 { display: grid; grid-template-columns: repeat(4, 1fr); gap: 6px; margin-bottom: 10px; }
          .box { background: #161A1E; border: 1px solid #252A32; padding: 9px; border-radius: 9px; }
          .m-lbl { font-size: 10px; color: #848E9C; font-weight: 700; }
          .m-val { font-size: 14px; font-weight: 800; margin-top: 3px; }
          .range-bar { height: 6px; background: #2B3139; border-radius: 4px; margin-top: 6px; overflow: hidden; }
          .range-fill { height: 100%; background: linear-gradient(90deg, #F6465D, #F0B90B, #0ECB81); }
          .mint-box { background: #161A1E; border: 1px dashed #0ECB81; padding: 10px; border-radius: 10px; margin-bottom: 10px; }
          .mint-addr { font-family: monospace; font-size: 11px; color: #EAECEF; word-break: break-all; margin: 5px 0 8px; }
          .btn-copy { background: #0ECB81; color: #0B0E11; border: none; padding: 8px 12px; border-radius: 7px; font-weight: 800; font-size: 12px; width: 100%; }
          .link-row { display: flex; gap: 6px; margin-bottom: 10px; flex-wrap: wrap; }
          .link-btn { flex: 1; text-align: center; background: #1E2329; color: #F0B90B; border: 1px solid #2B3139; padding: 9px; border-radius: 8px; font-size: 12px; font-weight: 700; }
        </style>
        </head>
        <body>

          <!-- TAB 1: MARKET -->
          <div id="tab-market">
            <div class="top-bar">
              <div class="brand">CRYPTO MARKET</div>
              <button class="pill-btn on" id="notifToggle" onclick="toggleAlerts()">Alerts: ON</button>
            </div>
            <input class="search-box" id="marketSearch" placeholder="Search 400+ coins (BTC, ETH, SOL, SUI, PEPE...)" onkeyup="renderMarket()">
            <div class="pill-row">
              <div class="pill active" id="mf-all" onclick="setMarketFilter('all')">All Pairs</div>
              <div class="pill" id="mf-watch" onclick="setMarketFilter('watch')">★ Watchlist</div>
              <div class="pill" id="mf-gainers" onclick="setMarketFilter('gainers')">Top Gainers</div>
              <div class="pill" id="mf-losers" onclick="setMarketFilter('losers')">Top Losers</div>
              <div class="pill" id="mf-spike" onclick="setMarketFilter('spike')">Volume Spikes</div>
            </div>
            <div id="marketList">Loading live Binance market...</div>
          </div>

          <!-- TAB 2: SIGNALS -->
          <div id="tab-signals" style="display:none;">
            <div class="top-bar">
              <div class="brand">LIVE SIGNALS &amp; RADAR</div>
              <button class="pill-btn" onclick="scanSignals()">Scan Now</button>
            </div>
            <div class="pill-row">
              <div class="pill active" id="sf-all" onclick="setSignalFilter('all')">All Signals</div>
              <div class="pill" id="sf-buy" onclick="setSignalFilter('buy')">BUY Setups</div>
              <div class="pill" id="sf-mom" onclick="setSignalFilter('mom')">Momentum / Breakout</div>
              <div class="pill" id="sf-pump" onclick="setSignalFilter('pump')">Sudden Pump / Dump</div>
            </div>
            <div id="signalList">Scanning market for BUY setups, breakouts &amp; pump/dumps...</div>
          </div>

          <!-- TAB 3: PUMP.FUN (SOLANA MEME COINS) -->
          <div id="tab-pump" style="display:none;">
            <div class="top-bar">
              <div class="brand-pump">PUMP.FUN RADAR (SOL)</div>
              <button class="pill-btn" onclick="loadPumpFun()">Refresh</button>
            </div>
            <input class="search-box" id="pumpSearch" placeholder="Search Solana meme name, symbol or mint address..." onkeyup="searchPumpTokens()">
            <div class="pill-row">
              <div class="pill active-green" id="pf-new" onclick="setPumpFilter('new')">New Tokens</div>
              <div class="pill" id="pf-trending" onclick="setPumpFilter('trending')">Trending / Boosted</div>
              <div class="pill" id="pf-spike" onclick="setPumpFilter('spike')">Volume Spikes</div>
            </div>
            <div id="pumpList">Scanning Solana Pump.fun tokens...</div>
          </div>

          <!-- COIN ANALYSIS MODAL -->
          <div id="coinModal" class="modal">
            <div class="row-flex" style="margin-bottom:10px;">
              <button class="pill-btn" onclick="closeModals()">← Back</button>
              <button class="pill-btn" id="modalStarBtn" onclick="toggleModalWatch()">★ Watchlist</button>
            </div>
            <div class="row-flex" style="align-items:baseline; margin-bottom:10px;">
              <div><h2 id="cTitle" style="margin:0;font-size:21px;">BTC/USDT</h2><div id="cVol" class="sub">24h Vol: --</div></div>
              <div id="cPrice" style="font-size:21px;font-weight:800;">$0.00</div>
            </div>
            <div id="cBanner" class="sig-banner sig-hold">
              <div><div class="m-lbl">TECHNICAL VERDICT</div><div id="cVerdict" style="font-size:18px;font-weight:800;">ANALYZING...</div></div>
              <div style="text-align:right;"><div class="m-lbl">1H RSI / EMA-20</div><div id="cInd" style="font-size:12px;font-weight:700;">--</div></div>
            </div>
            <div class="grid4">
              <div class="box" style="text-align:center;"><div class="m-lbl">15M</div><div id="tf15m" class="m-val" style="font-size:12px;">--</div></div>
              <div class="box" style="text-align:center;"><div class="m-lbl">1H</div><div id="tf1h" class="m-val" style="font-size:12px;">--</div></div>
              <div class="box" style="text-align:center;"><div class="m-lbl">4H</div><div id="tf4h" class="m-val" style="font-size:12px;">--</div></div>
              <div class="box" style="text-align:center;"><div class="m-lbl">1D</div><div id="tf1d" class="m-val" style="font-size:12px;">--</div></div>
            </div>
            <div class="grid2">
              <div class="box"><div class="m-lbl">7D LOW / HIGH</div><div id="cWeek" class="m-val" style="font-size:12px;">--</div><div class="range-bar"><div id="cWeekBar" class="range-fill" style="width:50%;"></div></div></div>
              <div class="box"><div class="m-lbl">30D LOW / HIGH</div><div id="cMonth" class="m-val" style="font-size:12px;">--</div><div class="range-bar"><div id="cMonthBar" class="range-fill" style="width:50%;"></div></div></div>
            </div>
            <div class="grid2">
              <div class="box"><div class="m-lbl">ENTRY LEVEL</div><div id="cEntry" class="m-val">--</div></div>
              <div class="box"><div class="m-lbl">STOP LOSS</div><div id="cSL" class="m-val" style="color:#F6465D;">--</div></div>
              <div class="box"><div class="m-lbl">TARGET 1</div><div id="cT1" class="m-val" style="color:#0ECB81;">--</div></div>
              <div class="box"><div class="m-lbl">TARGET 2</div><div id="cT2" class="m-val" style="color:#0ECB81;">--</div></div>
            </div>
            <div id="tvChartBox" style="height:290px; border-radius:12px; overflow:hidden; margin-bottom:14px;"></div>
          </div>

          <!-- PUMP.FUN TOKEN DETAIL MODAL -->
          <div id="pumpModal" class="modal">
            <div class="row-flex" style="margin-bottom:10px;">
              <button class="pill-btn" onclick="closeModals()">← Back to Pump.fun</button>
              <span id="pDexTag" class="tag tag-green">SOLANA DEX</span>
            </div>
            <div class="row-flex" style="align-items:baseline; margin-bottom:10px;">
              <div><h2 id="pName" style="margin:0;font-size:20px;color:#0ECB81;">TOKEN</h2><div id="pPairInfo" class="sub">Pair: --</div></div>
              <div style="text-align:right;"><div id="pPrice" style="font-size:20px;font-weight:800;">$0.00</div><div id="pChg1h" class="pos">--</div></div>
            </div>
            <div class="mint-box">
              <div class="m-lbl" style="color:#0ECB81;">FULL TOKEN MINT ADDRESS (SOLANA)</div>
              <div id="pMintText" class="mint-addr">--</div>
              <button class="btn-copy" onclick="copyMintAddress()">Copy Mint Address</button>
            </div>
            <div class="grid2">
              <div class="box"><div class="m-lbl">MARKET CAP / FDV</div><div id="pMcap" class="m-val">--</div></div>
              <div class="box"><div class="m-lbl">LIQUIDITY (USD)</div><div id="pLiq" class="m-val">--</div></div>
              <div class="box"><div class="m-lbl">24H VOLUME</div><div id="pVol24" class="m-val">--</div></div>
              <div class="box"><div class="m-lbl">1H / 5M VOLUME</div><div id="pVol1h" class="m-val">--</div></div>
            </div>
            <div class="link-row" id="pLinksRow"></div>
            <div style="height:340px; border-radius:12px; overflow:hidden; border:1px solid #252A32;">
              <iframe id="dexChartFrame" style="width:100%; height:100%; border:none;"></iframe>
            </div>
          </div>
                    <script src="https://s3.tradingview.com/tv.js"></script>
          <script>
            var currentTab = 'market';
            var allCoins = [], priceMap = {}, prevPrices = {};
            var watchlist = JSON.parse(localStorage.getItem('crypto_watchlist_v1')) || ['BTC', 'ETH', 'SOL', 'SUI'];
            var marketFilter = 'all', signalFilter = 'all', pumpFilter = 'new';
            var detectedSignals = [], pumpTokens = [], activeCoinSym = 'BTC', activeMint = '';
            var alertsEnabled = true, alertedKeys = {};

            function notify(key, title, msg) {
              if (!alertsEnabled) return;
              var now = Date.now();
              if (alertedKeys[key] && (now - alertedKeys[key]) < 600000) return;
              alertedKeys[key] = now;
              if (window.AndroidBridge && window.AndroidBridge.sendNotification) {
                window.AndroidBridge.sendNotification(title, msg);
              }
            }

            function toggleAlerts() {
              alertsEnabled = !alertsEnabled;
              var btn = document.getElementById('notifToggle');
              btn.innerText = alertsEnabled ? 'Alerts: ON' : 'Alerts: OFF';
              btn.className = alertsEnabled ? 'pill-btn on' : 'pill-btn';
            }

            window.switchTab = function(name) {
              closeModals();
              currentTab = name;
              ['market', 'signals', 'pump'].forEach(function(t) {
                document.getElementById('tab-' + t).style.display = (t === name) ? 'block' : 'none';
              });
              if (name === 'signals' && detectedSignals.length === 0) scanSignals();
              if (name === 'pump' && pumpTokens.length === 0) loadPumpFun();
            };

            function closeModals() {
              document.getElementById('coinModal').style.display = 'none';
              document.getElementById('pumpModal').style.display = 'none';
            }

            window.handleAndroidBack = function() {
              if (document.getElementById('coinModal').style.display === 'block' ||
                  document.getElementById('pumpModal').style.display === 'block') {
                closeModals();
                return 'HANDLED';
              }
              if (currentTab === 'market' && document.getElementById('marketSearch').value.trim() !== '') {
                document.getElementById('marketSearch').value = '';
                renderMarket();
                return 'HANDLED';
              }
              if (currentTab === 'pump' && document.getElementById('pumpSearch').value.trim() !== '') {
                document.getElementById('pumpSearch').value = '';
                loadPumpFun();
                return 'HANDLED';
              }
              if (currentTab !== 'market') {
                window.switchTab('market');
                return 'TAB_MARKET';
              }
              return 'EXIT';
            };

            function fmt(p) {
              if (!p && p !== 0) return '$0.00';
              if (p >= 1000) return '$' + p.toLocaleString('en-US', {maximumFractionDigits: 2});
              if (p >= 1) return '$' + p.toFixed(3);
              if (p >= 0.01) return '$' + p.toFixed(5);
              return '$' + p.toFixed(8);
            }

            function fmtCompact(n) {
              if (!n) return '$0';
              if (n >= 1e9) return '$' + (n / 1e9).toFixed(2) + 'B';
              if (n >= 1e6) return '$' + (n / 1e6).toFixed(2) + 'M';
              if (n >= 1e3) return '$' + (n / 1e3).toFixed(1) + 'K';
              return '$' + n.toFixed(0);
            }

            function toggleWatch(sym, ev) {
              if (ev) ev.stopPropagation();
              var idx = watchlist.indexOf(sym);
              if (idx === -1) watchlist.push(sym); else watchlist.splice(idx, 1);
              localStorage.setItem('crypto_watchlist_v1', JSON.stringify(watchlist));
              renderMarket();
              updateModalStar();
            }

            function toggleModalWatch() { toggleWatch(activeCoinSym, null); }
            function updateModalStar() {
              var isFav = watchlist.indexOf(activeCoinSym) !== -1;
              document.getElementById('modalStarBtn').innerText = isFav ? '★ In Watchlist' : '☆ Watchlist';
            }

            function setMarketFilter(f) {
              marketFilter = f;
              ['all', 'watch', 'gainers', 'losers', 'spike'].forEach(function(id) {
                document.getElementById('mf-' + id).className = (id === f) ? 'pill active' : 'pill';
              });
              renderMarket();
            }

            async function loadMarket() {
              try {
                var data = await (await fetch('https://data-api.binance.vision/api/v3/ticker/24hr')).json();
                var pairs = data.filter(function(x) {
                  return x.symbol.endsWith('USDT') && !x.symbol.includes('UPUSDT') && !x.symbol.includes('DOWNUSDT') && parseFloat(x.quoteVolume) > 400000;
                });
                pairs.sort(function(a, b) { return parseFloat(b.quoteVolume) - parseFloat(a.quoteVolume); });

                allCoins = pairs.map(function(x) {
                  var sym = x.symbol.replace('USDT', '');
                  var price = parseFloat(x.lastPrice);
                  var chg = parseFloat(x.priceChangePercent);
                  var vol = parseFloat(x.quoteVolume);
                  var isSpike = (vol > 45000000 && Math.abs(chg) >= 4.5);

                  // Sudden Pump / Dump & Volume Spike Detection
                  if (prevPrices[sym]) {
                    var stepPct = ((price - prevPrices[sym]) / prevPrices[sym]) * 100;
                    if (stepPct >= 2.2) {
                      notify('pump_' + sym, 'SUDDEN PUMP: ' + sym, sym + ' jumped +' + stepPct.toFixed(2) + '% to ' + fmt(price));
                    } else if (stepPct <= -2.2) {
                      notify('dump_' + sym, 'SUDDEN DUMP: ' + sym, sym + ' dropped ' + stepPct.toFixed(2) + '% to ' + fmt(price));
                    }
                  }
                  if (isSpike && watchlist.indexOf(sym) !== -1) {
                    notify('vol_' + sym, 'VOLUME SPIKE: ' + sym, sym + ' 24h Vol hit ' + fmtCompact(vol) + ' (' + chg.toFixed(2) + '%)');
                  }
                  prevPrices[sym] = price;

                  var obj = { sym: sym, price: price, chg: chg, vol: vol, spike: isSpike };
                  priceMap[sym] = obj;
                  return obj;
                });
                renderMarket();
              } catch (e) {
                document.getElementById('marketList').innerHTML = '<div class="card">Unable to connect to Binance API.</div>';
              }
            }

            function renderMarket() {
              var q = document.getElementById('marketSearch').value.trim().toUpperCase();
              var list = allCoins.slice();
              if (q) {
                list = list.filter(function(c) { return c.sym.indexOf(q) !== -1; });
              } else {
                if (marketFilter === 'watch') list = list.filter(function(c) { return watchlist.indexOf(c.sym) !== -1; });
                if (marketFilter === 'gainers') list.sort(function(a, b) { return b.chg - a.chg; });
                if (marketFilter === 'losers') list.sort(function(a, b) { return a.chg - b.chg; });
                if (marketFilter === 'spike') list = list.filter(function(c) { return c.spike; });
                list = list.slice(0, 80);
              }
              document.getElementById('marketList').innerHTML = list.length ? list.map(function(c) {
                var fav = watchlist.indexOf(c.sym) !== -1;
                var cls = c.chg >= 0 ? 'pos' : 'neg';
                var sign = c.chg >= 0 ? '+' : '';
                var badge = c.spike ? '<span class="tag tag-gold">VOL SPIKE</span>' : '';
                return '<div class="card row-flex" onclick="openCoinDetail(\'' + c.sym + '\')">' +
                  '<div class="row-flex" style="gap:8px;">' +
                    '<span class="star ' + (fav ? 'fav' : '') + '" onclick="toggleWatch(\'' + c.sym + '\', event)">' + (fav ? '★' : '☆') + '</span>' +
                    '<div><div class="sym">' + c.sym + '/USDT ' + badge + '</div><div class="sub">Vol: ' + fmtCompact(c.vol) + '</div></div>' +
                  '</div>' +
                  '<div style="text-align:right;"><div class="sym" style="justify-content:flex-end;">' + fmt(c.price) + '</div><div class="' + cls + '">' + sign + c.chg.toFixed(2) + '%</div></div>' +
                '</div>';
              }).join('') : '<div class="card">No matching coins found.</div>';
            }

            function calcRSI(closes, period) {
              if (closes.length <= period) return 50;
              var gains = 0, losses = 0;
              for (var i = closes.length - period; i < closes.length; i++) {
                var d = closes[i] - closes[i - 1];
                if (d >= 0) gains += d; else losses -= d;
              }
              return losses === 0 ? 100 : 100 - (100 / (1 + ((gains / period) / (losses / period))));
            }

            async function getTFData(sym, interval) {
              var klines = await (await fetch('https://data-api.binance.vision/api/v3/klines?symbol=' + sym + 'USDT&interval=' + interval + '&limit=30')).json();
              var closes = klines.map(function(k) { return parseFloat(k[4]); });
              var cur = closes[closes.length - 1], sum = 0;
              for (var i = closes.length - 20; i < closes.length; i++) sum += closes[i];
              var ema20 = sum / 20, rsi = calcRSI(closes, 14);
              return { bull: (cur > ema20 && rsi > 48), rsi: rsi, ema20: ema20, cur: cur, klines: klines };
            }

            function setSignalFilter(f) {
              signalFilter = f;
              ['all', 'buy', 'mom', 'pump'].forEach(function(id) {
                document.getElementById('sf-' + id).className = (id === f) ? 'pill active' : 'pill';
              });
              renderSignals();
            }

            async function scanSignals() {
              document.getElementById('signalList').innerHTML = '<div class="card">Scanning live setups, breakouts &amp; pump/dumps...</div>';
              var scanList = Array.from(new Set(watchlist.concat(['BTC', 'ETH', 'SOL', 'XRP', 'BNB', 'SUI', 'DOGE', 'AVAX', 'PEPE', 'WIF']))).slice(0, 14);
              var results = [];

              for (var i = 0; i < scanList.length; i++) {
                var sym = scanList[i];
                var m = priceMap[sym];
                if (!m) continue;
                try {
                  var k1h = await (await fetch('https://data-api.binance.vision/api/v3/klines?symbol=' + sym + 'USDT&interval=1h&limit=25')).json();
                  var closes = k1h.map(function(k) { return parseFloat(k[4]); });
                  var highs = k1h.map(function(k) { return parseFloat(k[2]); });
                  var vols = k1h.map(function(k) { return parseFloat(k[5]); });
                  var cur = closes[closes.length - 1];
                  var prevClose = closes[closes.length - 2];
                  var hChg = ((cur - prevClose) / prevClose) * 100;
                  var rsi = calcRSI(closes, 14);
                  var prevHigh = Math.max.apply(null, highs.slice(0, -1));
                  var avgVol = vols.slice(0, -1).reduce(function(a, b) { return a + b; }, 0) / (vols.length - 1);
                  var lastVol = vols[vols.length - 1];

                  if (rsi <= 36 || (cur > prevHigh * 0.998 && rsi > 52 && rsi < 70)) {
                    results.push({ sym: sym, type: 'buy', label: rsi <= 36 ? 'BUY SETUP (OVERSOLD)' : 'BUY BREAKOUT', tagCls: 'tag-green', desc: '1H RSI: ' + rsi.toFixed(1) + ' | Price: ' + fmt(cur) });
                    notify('buy_' + sym, 'BUY SETUP: ' + sym, sym + ' triggered ' + (rsi <= 36 ? 'Oversold Buy' : 'Breakout Buy') + ' at ' + fmt(cur));
                  }
                  if (lastVol > avgVol * 1.8 && Math.abs(hChg) >= 1.5) {
                    results.push({ sym: sym, type: 'mom', label: 'MOMENTUM SURGE', tagCls: 'tag-gold', desc: '1H Vol ' + (lastVol / avgVol).toFixed(1) + 'x avg | 1H Move: ' + hChg.toFixed(2) + '%' });
                  }
                  if (hChg >= 3.5 || m.chg >= 12) {
                    results.push({ sym: sym, type: 'pump', label: 'SUDDEN PUMP', tagCls: 'tag-green', desc: '1H: +' + hChg.toFixed(2) + '% | 24H: +' + m.chg.toFixed(2) + '%' });
                    notify('spump_' + sym, 'PUMP ALERT: ' + sym, sym + ' pumping +' + hChg.toFixed(2) + '% in 1H');
                  } else if (hChg <= -3.5 || m.chg <= -12) {
                    results.push({ sym: sym, type: 'pump', label: 'SUDDEN DUMP', tagCls: 'tag-red', desc: '1H: ' + hChg.toFixed(2) + '% | 24H: ' + m.chg.toFixed(2) + '%' });
                    notify('sdump_' + sym, 'DUMP ALERT: ' + sym, sym + ' dumping ' + hChg.toFixed(2) + '% in 1H');
                  }
                } catch (e) {}
              }
              detectedSignals = results;
              renderSignals();
            }

            function renderSignals() {
              var list = signalFilter === 'all' ? detectedSignals : detectedSignals.filter(function(s) { return s.type === signalFilter; });
              document.getElementById('signalList').innerHTML = list.length ? list.map(function(s) {
                var p = priceMap[s.sym] ? fmt(priceMap[s.sym].price) : '--';
                return '<div class="card row-flex" onclick="openCoinDetail(\'' + s.sym + '\')">' +
                  '<div><div class="sym">' + s.sym + '/USDT <span class="tag ' + s.tagCls + '">' + s.label + '</span></div><div class="sub">' + s.desc + '</div></div>' +
                  '<div class="sym">' + p + '</div>' +
                '</div>';
              }).join('') : '<div class="card">No active ' + signalFilter.toUpperCase() + ' triggers right now. Tap Scan Now to refresh.</div>';
            }

            async function openCoinDetail(sym) {
              activeCoinSym = sym;
              updateModalStar();
              document.getElementById('coinModal').style.display = 'block';
              window.scrollTo(0, 0);

              var m = priceMap[sym] || { price: 0, vol: 0 };
              document.getElementById('cTitle').innerText = sym + ' / USDT';
              document.getElementById('cPrice').innerText = fmt(m.price);
              document.getElementById('cVol').innerText = '24h Vol: ' + fmtCompact(m.vol);
              document.getElementById('cVerdict').innerText = 'ANALYZING...';

              document.getElementById('tvChartBox').innerHTML = '';
              new TradingView.widget({ "autosize": true, "symbol": "BINANCE:" + sym + "USDT", "interval": "60", "timezone": "Asia/Kolkata", "theme": "dark", "style": "1", "container_id": "tvChartBox" });

              try {
                var tfs = await Promise.all([getTFData(sym, '15m'), getTFData(sym, '1h'), getTFData(sym, '4h'), getTFData(sym, '1d')]);
                var ids = ['tf15m', 'tf1h', 'tf4h', 'tf1d'], bullCount = 0;
                tfs.forEach(function(t, i) {
                  if (t.bull) bullCount++;
                  var el = document.getElementById(ids[i]);
                  el.style.color = t.bull ? '#0ECB81' : '#F6465D';
                  el.innerText = (t.bull ? 'BULL ' : 'BEAR ') + '(' + t.rsi.toFixed(0) + ')';
                });

                var dK = tfs[3].klines, mH = -Infinity, mL = Infinity, wH = -Infinity, wL = Infinity;
                dK.forEach(function(k, idx) {
                  var h = parseFloat(k[2]), l = parseFloat(k[3]);
                  if (h > mH) mH = h; if (l < mL) mL = l;
                  if (idx >= dK.length - 7) { if (h > wH) wH = h; if (l < wL) wL = l; }
                });
                var cur = m.price || tfs[1].cur;
                document.getElementById('cWeek').innerText = fmt(wL) + ' - ' + fmt(wH);
                document.getElementById('cWeekBar').style.width = (wH > wL ? Math.min(100, Math.max(5, ((cur - wL) / (wH - wL)) * 100)) : 50) + '%';
                document.getElementById('cMonth').innerText = fmt(mL) + ' - ' + fmt(mH);
                document.getElementById('cMonthBar').style.width = (mH > mL ? Math.min(100, Math.max(5, ((cur - mL) / (mH - mL)) * 100)) : 50) + '%';

                var hK = tfs[1].klines, atrSum = 0;
                for (var i = hK.length - 14; i < hK.length; i++) atrSum += (parseFloat(hK[i][2]) - parseFloat(hK[i][3]));
                var atr = atrSum / 14, rsi1h = tfs[1].rsi, ema1h = tfs[1].ema20;

                var verdict = 'HOLD / NEUTRAL', bCls = 'sig-banner sig-hold', sl = cur - 1.5 * atr, t1 = cur + 2.0 * atr, t2 = cur + 3.5 * atr;
                if (bullCount >= 3 || rsi1h <= 35) { verdict = 'BUY SETUP (' + bullCount + '/4 TF)'; bCls = 'sig-banner sig-buy'; }
                else if (bullCount <= 1 && rsi1h >= 65) { verdict = 'SELL / OVERBOUGHT'; bCls = 'sig-banner sig-sell'; sl = cur + 1.2 * atr; t1 = ema1h; t2 = ema1h - 1.5 * atr; }

                document.getElementById('cBanner').className = bCls;
                document.getElementById('cVerdict').innerText = verdict;
                document.getElementById('cInd').innerText = 'RSI: ' + rsi1h.toFixed(1) + ' | EMA: ' + fmt(ema1h);
                document.getElementById('cEntry').innerText = fmt(cur);
                document.getElementById('cSL').innerText = fmt(sl);
                document.getElementById('cT1').innerText = fmt(t1);
                document.getElementById('cT2').innerText = fmt(t2);
              } catch (e) { document.getElementById('cVerdict').innerText = 'DATA ERROR'; }
            }

                        function setPumpFilter(f) {
              pumpFilter = f;
              ['new', 'trending', 'spike'].forEach(function(id) {
                document.getElementById('pf-' + id).className = (id === f) ? 'pill active-green' : 'pill';
              });
              renderPumpTokens();
            }

            async function loadPumpFun() {
              document.getElementById('pumpList').innerHTML = '<div class="card">Fetching live Solana Pump.fun tokens...</div>';
              try {
                var ep = (pumpFilter === 'trending')
                  ? 'https://api.dexscreener.com/token-boosts/top/v1'
                  : 'https://api.dexscreener.com/token-profiles/latest/v1';
                var profiles = await (await fetch(ep)).json();
                var solAddrs = [];
                profiles.forEach(function(p) {
                  if (p.chainId === 'solana' && p.tokenAddress && solAddrs.indexOf(p.tokenAddress) === -1) {
                    solAddrs.push(p.tokenAddress);
                  }
                });
                if (solAddrs.length === 0) throw new Error('No Solana tokens');

                var batch = solAddrs.slice(0, 28).join(',');
                var pairs = await (await fetch('https://api.dexscreener.com/tokens/v1/solana/' + batch)).json();

                var bestMap = {};
                pairs.forEach(function(pair) {
                  var addr = pair.baseToken.address;
                  var liq = pair.liquidity ? pair.liquidity.usd : 0;
                  if (!bestMap[addr] || liq > (bestMap[addr].liquidity ? bestMap[addr].liquidity.usd : 0)) {
                    bestMap[addr] = pair;
                  }
                });

                pumpTokens = Object.keys(bestMap).map(function(k) { return bestMap[k]; });
                pumpTokens.forEach(function(t) {
                  var v1h = t.volume ? (t.volume.h1 || 0) : 0;
                  var chg1h = t.priceChange ? (t.priceChange.h1 || 0) : 0;
                  if (v1h > 50000 && chg1h > 25) {
                    notify('pf_' + t.baseToken.address, 'PUMP.FUN ALERT: ' + t.baseToken.symbol,
                      t.baseToken.symbol + ' +' + chg1h.toFixed(1) + '% (1H) | Vol: ' + fmtCompact(v1h));
                  }
                });
                renderPumpTokens();
              } catch (e) {
                document.getElementById('pumpList').innerHTML = '<div class="card">Unable to load Pump.fun feed right now. Tap Refresh.</div>';
              }
            }

            async function searchPumpTokens() {
              var q = document.getElementById('pumpSearch').value.trim();
              if (q.length < 2) { if (q.length === 0) renderPumpTokens(); return; }
              try {
                var data = await (await fetch('https://api.dexscreener.com/latest/dex/search?q=' + encodeURIComponent(q))).json();
                var solPairs = (data.pairs || []).filter(function(p) { return p.chainId === 'solana'; });
                pumpTokens = solPairs.slice(0, 25);
                renderPumpTokens();
              } catch (e) {}
            }

            function renderPumpTokens() {
              var list = pumpTokens.slice();
              if (pumpFilter === 'spike') {
                list.sort(function(a, b) {
                  var va = a.volume ? (a.volume.h1 || 0) : 0;
                  var vb = b.volume ? (b.volume.h1 || 0) : 0;
                  return vb - va;
                });
              }
              document.getElementById('pumpList').innerHTML = list.length ? list.map(function(t, idx) {
                var sym = t.baseToken.symbol;
                var addr = t.baseToken.address;
                var shortAddr = addr.slice(0, 5) + '...' + addr.slice(-4);
                var isPump = addr.toLowerCase().endsWith('pump') || t.dexId === 'pumpswap';
                var price = parseFloat(t.priceUsd || 0);
                var chg1h = t.priceChange ? (t.priceChange.h1 || 0) : 0;
                var mcap = t.marketCap || t.fdv || 0;
                var vol1h = t.volume ? (t.volume.h1 || 0) : 0;
                var cls = chg1h >= 0 ? 'pos' : 'neg';
                var badge = isPump ? '<span class="tag tag-green">PUMP.FUN</span>' : '<span class="tag tag-gold">' + t.dexId.toUpperCase() + '</span>';

                return '<div class="card row-flex" onclick="openPumpDetail(' + idx + ')">' +
                  '<div>' +
                    '<div class="sym">' + sym + ' ' + badge + '</div>' +
                    '<div class="sub">MC: ' + fmtCompact(mcap) + ' • 1H Vol: ' + fmtCompact(vol1h) + ' • ' + shortAddr + '</div>' +
                  '</div>' +
                  '<div style="text-align:right;">' +
                    '<div class="sym" style="justify-content:flex-end;">' + fmt(price) + '</div>' +
                    '<div class="' + cls + '">' + (chg1h >= 0 ? '+' : '') + chg1h.toFixed(1) + '% (1H)</div>' +
                  '</div>' +
                '</div>';
              }).join('') : '<div class="card">No Solana tokens found.</div>';
            }

            function openPumpDetail(idx) {
              var list = pumpTokens.slice();
              if (pumpFilter === 'spike') {
                list.sort(function(a, b) { return (b.volume ? b.volume.h1 || 0 : 0) - (a.volume ? a.volume.h1 || 0 : 0); });
              }
              var t = list[idx];
              if (!t) return;
              activeMint = t.baseToken.address;

              document.getElementById('pumpModal').style.display = 'block';
              window.scrollTo(0, 0);

              document.getElementById('pName').innerText = t.baseToken.name + ' (' + t.baseToken.symbol + ')';
              document.getElementById('pPairInfo').innerText = 'DEX: ' + t.dexId.toUpperCase() + ' | Pair: ' + t.pairAddress.slice(0, 6) + '...';
              document.getElementById('pDexTag').innerText = activeMint.toLowerCase().endsWith('pump') ? 'PUMP.FUN MINT' : t.dexId.toUpperCase();
              document.getElementById('pPrice').innerText = fmt(parseFloat(t.priceUsd || 0));

              var chg1h = t.priceChange ? (t.priceChange.h1 || 0) : 0;
              var chgEl = document.getElementById('pChg1h');
              chgEl.className = chg1h >= 0 ? 'pos' : 'neg';
              chgEl.innerText = (chg1h >= 0 ? '+' : '') + chg1h.toFixed(2) + '% (1H)';

              document.getElementById('pMintText').innerText = activeMint;
              document.getElementById('pMcap').innerText = fmtCompact(t.marketCap || t.fdv || 0);
              document.getElementById('pLiq').innerText = fmtCompact(t.liquidity ? t.liquidity.usd : 0);
              document.getElementById('pVol24').innerText = fmtCompact(t.volume ? t.volume.h24 : 0);
              document.getElementById('pVol1h').innerText = fmtCompact(t.volume ? t.volume.h1 : 0) + ' / ' + fmtCompact(t.volume ? t.volume.m5 : 0);

              var linksHtml = '<div class="link-btn" onclick="openExt(\'https://pump.fun/coin/' + activeMint + '\')">Pump.fun</div>' +
                              '<div class="link-btn" onclick="openExt(\'https://dexscreener.com/solana/' + t.pairAddress + '\')">DexScreener</div>' +
                              '<div class="link-btn" onclick="openExt(\'https://solscan.io/token/' + activeMint + '\')">Solscan</div>';
              if (t.info && t.info.socials) {
                t.info.socials.slice(0, 2).forEach(function(s) {
                  linksHtml += '<div class="link-btn" onclick="openExt(\'' + s.url + '\')">' + s.type.toUpperCase() + '</div>';
                });
              }
              document.getElementById('pLinksRow').innerHTML = linksHtml;
              document.getElementById('dexChartFrame').src = 'https://dexscreener.com/solana/' + t.pairAddress + '?embed=1&theme=dark&trades=0&info=0';
            }

            function copyMintAddress() {
              if (window.AndroidBridge && window.AndroidBridge.copyText) {
                window.AndroidBridge.copyText(activeMint);
              } else if (navigator.clipboard) {
                navigator.clipboard.writeText(activeMint);
              }
            }

            function openExt(url) {
              if (window.AndroidBridge && window.AndroidBridge.openExternalUrl) {
                window.AndroidBridge.openExternalUrl(url);
              } else {
                window.open(url, '_blank');
              }
            }

            loadMarket();
            setInterval(loadMarket, 15000);
            setInterval(function() { if (currentTab === 'signals') scanSignals(); }, 45000);
          </script>
        </body>
        </html>
        """.trimIndent()
        webView.loadDataWithBaseURL("https://tradingview.com", html, "text/html", "UTF-8", null)
    }
}
