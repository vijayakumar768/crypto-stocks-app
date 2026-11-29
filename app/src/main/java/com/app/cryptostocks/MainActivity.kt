package com.app.cryptostocks

import android.annotation.SuppressLint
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

        val bottomNav = BottomNavigationView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(Color.parseColor("#161A1E"))
            menu.add(0, 1, 0, "Crypto Pro").setIcon(android.R.drawable.ic_menu_compass)
            menu.add(0, 2, 1, "Stocks (NSE)").setIcon(android.R.drawable.ic_menu_sort_by_size)
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                1 -> loadCryptoPro()
                2 -> loadStocksPro()
            }
            true
        }

        root.addView(webView)
        root.addView(bottomNav)
        setContentView(root)

        loadCryptoPro()
    }

    private fun loadCryptoPro() {
        val html = """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>
          * { box-sizing: border-box; }
          body { font-family: -apple-system, BlinkMacSystemFont, sans-serif; background: #0B0E11; color: #EAECEF; margin: 0; padding: 12px; }
          .header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
          .header h2 { color: #F0B90B; margin: 0; font-size: 20px; }
          .live-dot { background: rgba(14,203,129,0.15); color: #0ECB81; padding: 4px 8px; border-radius: 6px; font-size: 11px; font-weight: bold; }
          .search { width: 100%; padding: 10px 12px; border-radius: 8px; border: 1px solid #2B3139; background: #161A1E; color: #fff; margin-bottom: 12px; font-size: 14px; }
          .coin-card { background: #1E2329; padding: 12px 14px; border-radius: 10px; margin-bottom: 8px; display: flex; justify-content: space-between; align-items: center; border: 1px solid transparent; cursor: pointer; }
          .coin-card:active { border-color: #F0B90B; background: #262C34; }
          .sym { font-weight: 700; font-size: 15px; }
          .sub { color: #848E9C; font-size: 12px; margin-top: 2px; }
          .pos { color: #0ECB81; font-weight: 600; font-size: 13px; }
          .neg { color: #F6465D; font-weight: 600; font-size: 13px; }
          .section-title { color: #848E9C; font-size: 12px; font-weight: 700; letter-spacing: 0.5px; margin: 16px 0 8px; }
          .news-card { background: #1E2329; padding: 12px; border-radius: 10px; margin-bottom: 8px; }
          .news-card a { color: #EAECEF; text-decoration: none; font-size: 14px; font-weight: 500; line-height: 1.4; display: block; }
          .news-meta { color: #F0B90B; font-size: 11px; margin-top: 5px; }

          /* Full Analysis Detail Overlay */
          #detailModal { display: none; position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: #0B0E11; z-index: 999; overflow-y: auto; padding: 14px; }
          .back-btn { background: #2B3139; color: #EAECEF; border: none; padding: 8px 14px; border-radius: 8px; font-weight: 600; font-size: 13px; margin-bottom: 12px; }
          .signal-banner { padding: 14px; border-radius: 12px; margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center; }
          .sig-buy { background: rgba(14,203,129,0.16); border: 1px solid #0ECB81; color: #0ECB81; }
          .sig-sell { background: rgba(246,70,93,0.16); border: 1px solid #F6465D; color: #F6465D; }
          .sig-hold { background: rgba(240,185,11,0.16); border: 1px solid #F0B90B; color: #F0B90B; }
          .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; margin-bottom: 12px; }
          .box { background: #1E2329; padding: 11px; border-radius: 10px; }
          .box-lbl { color: #848E9C; font-size: 11px; }
          .box-val { font-size: 16px; font-weight: 700; margin-top: 4px; }
          .reason-box { background: #161A1E; border-left: 3px solid #F0B90B; padding: 10px 12px; border-radius: 6px; font-size: 13px; color: #B7BDC6; margin-bottom: 12px; line-height: 1.45; }
        </style>
        </head>
        <body>

          <div id="homeView">
            <div class="header">
              <h2>Crypto Terminal Pro</h2>
              <span class="live-dot">● LIVE BINANCE DATA</span>
            </div>
            <input class="search" id="searchBox" placeholder="Search coin (BTC, ETH, SOL, XRP, SUI...)" onkeyup="filterCoins()">
            <div class="section-title">TAP ANY COIN FOR BUY/HOLD SIGNAL & ENTRY/EXIT</div>
            <div id="coinList">Loading live market...</div>

            <div class="section-title">LIVE CRYPTO MARKET NEWS</div>
            <div id="newsList">Loading latest headlines...</div>
          </div>

          <div id="detailModal">
            <button class="back-btn" onclick="closeDetail()">← Back to Market</button>
            <div style="display:flex; justify-content:space-between; align-items:baseline; margin-bottom:10px;">
              <div>
                <h2 id="dTitle" style="margin:0; font-size:22px;">BTC / USDT</h2>
                <div id="dSub" style="color:#848E9C; font-size:12px;">1H Technical Analysis</div>
              </div>
              <div id="dPrice" style="font-size:22px; font-weight:700;">$0.00</div>
            </div>

            <div id="dBanner" class="signal-banner sig-hold">
              <div>
                <div style="font-size:11px; opacity:0.85;">ALGORITHMIC VERDICT</div>
                <div id="dVerdict" style="font-size:20px; font-weight:800;">ANALYZING...</div>
              </div>
              <div style="text-align:right;">
                <div style="font-size:11px; opacity:0.85;">RSI (14) / EMA-20</div>
                <div id="dIndicators" style="font-size:14px; font-weight:700;">--</div>
              </div>
            </div>

            <div class="grid">
              <div class="box">
                <div class="box-lbl">ENTRY ZONE</div>
                <div id="dEntry" class="box-val" style="color:#EAECEF;">--</div>
              </div>
              <div class="box">
                <div class="box-lbl">STOP LOSS (SL)</div>
                <div id="dSL" class="box-val" style="color:#F6465D;">--</div>
              </div>
              <div class="box">
                <div class="box-lbl">EXIT / TARGET 1</div>
                <div id="dT1" class="box-val" style="color:#0ECB81;">--</div>
              </div>
              <div class="box">
                <div class="box-lbl">EXIT / TARGET 2</div>
                <div id="dT2" class="box-val" style="color:#0ECB81;">--</div>
              </div>
            </div>

            <div id="dReason" class="reason-box">Calculating support, resistance, and momentum...</div>

            <div class="section-title">LIVE INTERACTIVE CHART</div>
            <div id="tvContainer" style="height:290px; border-radius:10px; overflow:hidden; margin-bottom:14px;"></div>

            <div class="section-title" id="dNewsHeader">COIN NEWS</div>
            <div id="dNewsList"></div>
          </div>

          <script src="https://s3.tradingview.com/tv.js"></script>
          <script>
            const COINS = [
              { sym: 'BTC', name: 'Bitcoin' },
              { sym: 'ETH', name: 'Ethereum' },
              { sym: 'SOL', name: 'Solana' },
              { sym: 'XRP', name: 'Ripple' },
              { sym: 'BNB', name: 'BNB Chain' },
              { sym: 'DOGE', name: 'Dogecoin' },
              { sym: 'SUI', name: 'Sui Network' },
              { sym: 'AVAX', name: 'Avalanche' },
              { sym: 'ADA', name: 'Cardano' },
              { sym: 'LINK', name: 'Chainlink' }
            ];
            let marketMap = {};
            let allNews = [];

            function fmt(p) {
              if (p >= 1000) return '$' + p.toLocaleString('en-US', {maximumFractionDigits: 2});
              if (p >= 1) return '$' + p.toFixed(3);
              return '$' + p.toFixed(5);
            }

            async function loadMarket() {
              try {
                const symbols = JSON.stringify(COINS.map(c => c.sym + 'USDT'));
                const res = await fetch('https://data-api.binance.vision/api/v3/ticker/24hr?symbols=' + encodeURIComponent(symbols));
                const data = await res.json();
                data.forEach(item => {
                  const base = item.symbol.replace('USDT', '');
                  marketMap[base] = {
                    price: parseFloat(item.lastPrice),
                    change: parseFloat(item.priceChangePercent),
                    high: parseFloat(item.highPrice),
                    low: parseFloat(item.lowPrice),
                    vol: parseFloat(item.quoteVolume)
                  };
                });
                renderCoins(COINS);
              } catch (e) {
                document.getElementById('coinList').innerHTML = '<div class="news-card">Unable to connect to Binance API. Check internet.</div>';
              }
            }

            function renderCoins(list) {
              document.getElementById('coinList').innerHTML = list.map(c => {
                const m = marketMap[c.sym] || { price: 0, change: 0 };
                const cls = m.change >= 0 ? 'pos' : 'neg';
                const sign = m.change >= 0 ? '+' : '';
                return `<div class="coin-card" onclick="openCoin('${'$'}{c.sym}', '${'$'}{c.name}')">
                  <div>
                    <div class="sym">${'$'}{c.name} <span style="color:#848E9C;font-weight:400;">(${'$'}{c.sym})</span></div>
                    <div class="sub">Tap for Buy/Hold & Entry/Exit →</div>
                  </div>
                  <div style="text-align:right;">
                    <div class="sym">${'$'}{fmt(m.price)}</div>
                    <div class="${'$'}{cls}">${'$'}{sign}${'$'}{m.change.toFixed(2)}%</div>
                  </div>
                </div>`;
              }).join('');
            }

            function filterCoins() {
              const q = document.getElementById('searchBox').value.toUpperCase();
              renderCoins(COINS.filter(c => c.sym.includes(q) || c.name.toUpperCase().includes(q)));
            }

            async function loadNews() {
              try {
                const res = await fetch('https://min-api.cryptocompare.com/data/v2/news/?lang=EN');
                const json = await res.json();
                allNews = json.Data || [];
                document.getElementById('newsList').innerHTML = allNews.slice(0, 8).map(n =>
                  `<div class="news-card">
                    <a href="${'$'}{n.url}">${'$'}{n.title}</a>
                    <div class="news-meta">${'$'}{n.source_info.name} • ${'$'}{new Date(n.published_on * 1000).toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'})}</div>
                  </div>`
                ).join('');
              } catch (e) {
                document.getElementById('newsList').innerHTML = '<div class="news-card">News feed temporarily unavailable.</div>';
              }
            }

            function calcRSI(closes, period = 14) {
              if (closes.length <= period) return 50;
              let gains = 0, losses = 0;
              for (let i = closes.length - period; i < closes.length; i++) {
                let diff = closes[i] - closes[i - 1];
                if (diff >= 0) gains += diff; else losses -= diff;
              }
              if (losses === 0) return 100;
              let rs = (gains / period) / (losses / period);
              return 100 - (100 / (1 + rs));
            }

            async function openCoin(sym, name) {
              document.getElementById('homeView').style.display = 'none';
              document.getElementById('detailModal').style.display = 'block';
              window.scrollTo(0, 0);

              document.getElementById('dTitle').innerText = `${'$'}{name} (${'$'}{sym}/USDT)`;
              const m = marketMap[sym] || { price: 0 };
              document.getElementById('dPrice').innerText = fmt(m.price);
              document.getElementById('dVerdict').innerText = 'CALCULATING...';

              // Load TradingView Chart for clicked coin
              document.getElementById('tvContainer').innerHTML = '';
              new TradingView.widget({
                "autosize": true,
                "symbol": `BINANCE:${'$'}{sym}USDT`,
                "interval": "60",
                "timezone": "Asia/Kolkata",
                "theme": "dark",
                "style": "1",
                "container_id": "tvContainer"
              });

              // Fetch 50 hourly candles from Binance to compute real RSI, EMA & ATR
              try {
                const res = await fetch(`https://data-api.binance.vision/api/v3/klines?symbol=${'$'}{sym}USDT&interval=1h&limit=50`);
                const klines = await res.json();
                const closes = klines.map(k => parseFloat(k[4]));
                const highs = klines.map(k => parseFloat(k[2]));
                const lows = klines.map(k => parseFloat(k[3]));

                const current = closes[closes.length - 1];
                const rsi = calcRSI(closes, 14);
                const ema20 = closes.slice(-20).reduce((a, b) => a + b, 0) / 20;

                // Average True Range (14h) for realistic Stop Loss & Targets
                let atrSum = 0;
                for (let i = klines.length - 14; i < klines.length; i++) {
                  atrSum += (highs[i] - lows[i]);
                }
                const atr = atrSum / 14;

                let verdict = 'HOLD / ACCUMULATE';
                let bannerClass = 'signal-banner sig-hold';
                let reason = '';
                let entry = current;
                let sl = current - (1.5 * atr);
                let t1 = current + (2.0 * atr);
                let t2 = current + (3.5 * atr);

                if (rsi <= 35) {
                  verdict = 'STRONG BUY (OVERSOLD)';
                  bannerClass = 'signal-banner sig-buy';
                  entry = current;
                  sl = current - (1.2 * atr);
                  t1 = current + (2.2 * atr);
                  t2 = current + (4.0 * atr);
                  reason = `RSI is oversold at ${'$'}{rsi.toFixed(1)}, indicating strong rebound potential. Enter near ${'$'}{fmt(entry)} with strict Stop-Loss at ${'$'}{fmt(sl)}.`;
                } else if (current > ema20 && rsi > 45 && rsi < 68) {
                  verdict = 'BUY (UPTREND MOMENTUM)';
                  bannerClass = 'signal-banner sig-buy';
                  entry = (current + ema20) / 2;
                  sl = ema20 - (1.0 * atr);
                  t1 = current + (2.0 * atr);
                  t2 = current + (3.5 * atr);
                  reason = `Price is trading above 20-EMA (${'$'}{fmt(ema20)}) with healthy RSI (${'$'}{rsi.toFixed(1)}). Pullback entry near ${'$'}{fmt(entry)} offers favorable risk-reward.`;
                } else if (rsi >= 70) {
                  verdict = 'SELL / BOOK PROFIT';
                  bannerClass = 'signal-banner sig-sell';
                  entry = ema20;
                  sl = current + (1.2 * atr);
                  t1 = ema20;
                  t2 = ema20 - (1.5 * atr);
                  reason = `RSI is overbought at ${'$'}{rsi.toFixed(1)}. Avoid chasing at top; book partial profits or wait for pullback near ${'$'}{fmt(ema20)}.`;
                } else {
                  reason = `Market is consolidating near 20-EMA (${'$'}{fmt(ema20)}) with neutral RSI (${'$'}{rsi.toFixed(1)}). Hold existing positions; fresh buy trigger above ${'$'}{fmt(current + 0.5 * atr)}.`;
                }

                document.getElementById('dBanner').className = bannerClass;
                document.getElementById('dVerdict').innerText = verdict;
                document.getElementById('dIndicators').innerText = `RSI: ${'$'}{rsi.toFixed(1)} | EMA: ${'$'}{fmt(ema20)}`;
                document.getElementById('dEntry').innerText = fmt(entry);
                document.getElementById('dSL').innerText = fmt(sl);
                document.getElementById('dT1').innerText = fmt(t1);
                document.getElementById('dT2').innerText = fmt(t2);
                document.getElementById('dReason').innerText = reason;
              } catch (e) {
                document.getElementById('dVerdict').innerText = 'DATA ERROR';
              }

              // Filter news for this specific coin
              document.getElementById('dNewsHeader').innerText = `${'$'}{name.toUpperCase()} LATEST NEWS`;
              const related = allNews.filter(n =>
                n.title.toUpperCase().includes(sym) ||
                n.title.toUpperCase().includes(name.toUpperCase()) ||
                (n.categories && n.categories.toUpperCase().includes(sym))
              );
              const showNews = related.length > 0 ? related.slice(0, 5) : allNews.slice(0, 4);
              document.getElementById('dNewsList').innerHTML = showNews.map(n =>
                `<div class="news-card">
                  <a href="${'$'}{n.url}">${'$'}{n.title}</a>
                  <div class="news-meta">${'$'}{n.source_info.name}</div>
                </div>`
              ).join('');
            }

            function closeDetail() {
              document.getElementById('detailModal').style.display = 'none';
              document.getElementById('homeView').style.display = 'block';
            }

            loadMarket();
            loadNews();
          </script>
        </body>
        </html>
        """.trimIndent()
        webView.loadDataWithBaseURL("https://tradingview.com", html, "text/html", "UTF-8", null)
    }

    private fun loadStocksPro() {
        val html = """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>
          body { font-family: -apple-system, sans-serif; background: #0B0E11; color: #EAECEF; margin: 0; padding: 12px; }
          h2 { color: #0ECB81; margin: 0 0 10px; font-size: 20px; }
          .card { background: #1E2329; padding: 12px; border-radius: 10px; margin-bottom: 10px; }
          .buy { color: #0ECB81; font-weight: bold; }
          .tag { background: #2B3139; padding: 3px 8px; border-radius: 5px; font-size: 11px; }
          .row { display:flex; justify-content:space-between; padding:10px 0; border-bottom:1px solid #2B3139; }
          a { color: #EAECEF; text-decoration: none; font-size: 14px; }
        </style>
        </head>
        <body>
          <h2>Indian Stocks (NSE / BSE)</h2>
          <div class="card">
            <div style="font-size:12px; color:#848E9C; margin-bottom:6px;">SWING & POSITIONAL CA
