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
              <span class="live-dot">LIVE BINANCE</span>
            </div>
            <input class="search" id="searchBox" placeholder="Search coin (BTC, ETH, SOL, XRP, SUI...)" onkeyup="filterCoins()">
            <div class="section-title">TAP ANY COIN FOR BUY/HOLD &amp; ENTRY/EXIT</div>
            <div id="coinList">Loading live market...</div>

            <div class="section-title">LIVE CRYPTO MARKET NEWS</div>
            <div id="newsList">Loading latest headlines...</div>
          </div>

          <div id="detailModal">
            <button class="back-btn" onclick="closeDetail()">Back to Market</button>
            <div style="display:flex; justify-content:space-between; align-items:baseline; margin-bottom:10px;">
              <div>
                <h2 id="dTitle" style="margin:0; font-size:22px;">BTC / USDT</h2>
                <div id="dSub" style="color:#848E9C; font-size:12px;">1H Technical Analysis</div>
              </div>
              <div id="dPrice" style="font-size:22px; font-weight:700;">0.00</div>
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
            var COINS = [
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
            var marketMap = {};
            var allNews = [];

            function fmt(p) {
              if (!p) return '$0.00';
              if (p >= 1000) return '$' + p.toLocaleString('en-US', {maximumFractionDigits: 2});
              if (p >= 1) return '$' + p.toFixed(3);
              return '$' + p.toFixed(5);
            }

            async function loadMarket() {
              try {
                var symbols = JSON.stringify(COINS.map(function(c) { return c.sym + 'USDT'; }));
                var res = await fetch('https://data-api.binance.vision/api/v3/ticker/24hr?symbols=' + encodeURIComponent(symbols));
                var data = await res.json();
                data.forEach(function(item) {
                  var base = item.symbol.replace('USDT', '');
                  marketMap[base] = {
                    price: parseFloat(item.lastPrice),
                    change: parseFloat(item.priceChangePercent)
                  };
                });
                renderCoins(COINS);
              } catch (e) {
                document.getElementById('coinList').innerHTML = '<div class="news-card">Unable to connect to Binance API. Check internet.</div>';
              }
            }

            function renderCoins(list) {
              document.getElementById('coinList').innerHTML = list.map(function(c) {
                var m = marketMap[c.sym] || { price: 0, change: 0 };
                var cls = m.change >= 0 ? 'pos' : 'neg';
                var sign = m.change >= 0 ? '+' : '';
                return '<div class="coin-card" onclick="openCoin(\'' + c.sym + '\', \'' + c.name + '\')">' +
                  '<div>' +
                    '<div class="sym">' + c.name + ' <span style="color:#848E9C;font-weight:400;">(' + c.sym + ')</span></div>' +
                    '<div class="sub">Tap for Buy/Hold &amp; Entry/Exit</div>' +
                  '</div>' +
                  '<div style="text-align:right;">' +
                    '<div class="sym">' + fmt(m.price) + '</div>' +
                    '<div class="' + cls + '">' + sign + m.change.toFixed(2) + '%</div>' +
                  '</div>' +
                '</div>';
              }).join('');
            }

            function filterCoins() {
              var q = document.getElementById('searchBox').value.toUpperCase();
              renderCoins(COINS.filter(function(c) {
                return c.sym.indexOf(q) !== -1 || c.name.toUpperCase().indexOf(q) !== -1;
              }));
            }

            async function loadNews() {
              try {
                var res = await fetch('https://min-api.cryptocompare.com/data/v2/news/?lang=EN');
                var json = await res.json();
                allNews = json.Data || [];
                document.getElementById('newsList').innerHTML = allNews.slice(0, 8).map(function(n) {
                  var timeStr = new Date(n.published_on * 1000).toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'});
                  return '<div class="news-card">' +
                    '<a href="' + n.url + '">' + n.title + '</a>' +
                    '<div class="news-meta">' + n.source_info.name + ' - ' + timeStr + '</div>' +
                  '</div>';
                }).join('');
              } catch (e) {
                document.getElementById('newsList').innerHTML = '<div class="news-card">News feed temporarily unavailable.</div>';
              }
            }

            function calcRSI(closes, period) {
              if (closes.length <= period) return 50;
              var gains = 0, losses = 0;
              for (var i = closes.length - period; i < closes.length; i++) {
                var diff = closes[i] - closes[i - 1];
                if (diff >= 0) gains += diff; else losses -= diff;
              }
              if (losses === 0) return 100;
              var rs = (gains / period) / (losses / period);
              return 100 - (100 / (1 + rs));
            }

            async function openCoin(sym, name) {
              document.getElementById('homeView').style.display = 'none';
              document.getElementById('detailModal').style.display = 'block';
              window.scrollTo(0, 0);

              document.getElementById('dTitle').innerText = name + ' (' + sym + '/USDT)';
              var m = marketMap[sym] || { price: 0 };
              document.getElementById('dPrice').innerText = fmt(m.price);
              document.getElementById('dVerdict').innerText = 'CALCULATING...';

              document.getElementById('tvContainer').innerHTML = '';
              new TradingView.widget({
                "autosize": true,
                "symbol": "BINANCE:" + sym + "USDT",
                "interval": "60",
                "timezone": "Asia/Kolkata",
                "theme": "dark",
                "style": "1",
                "container_id": "tvContainer"
              });

              try {
                var res = await fetch('https://data-api.binance.vision/api/v3/klines?symbol=' + sym + 'USDT&interval=1h&limit=50');
                var klines = await res.json();
                var closes = klines.map(function(k) { return parseFloat(k[4]); });
                var highs = klines.map(function(k) { return parseFloat(k[2]); });
                var lows = klines.map(function(k) { return parseFloat(k[3]); });

                var current = closes[closes.length - 1];
                var rsi = calcRSI(closes, 14);
                var sum20 = 0;
                for (var j = closes.length - 20; j < closes.length; j++) sum20 += closes[j];
                var ema20 = sum20 / 20;

                var atrSum = 0;
                for (var i = klines.length - 14; i < klines.length; i++) {
                  atrSum += (highs[i] - lows[i]);
                }
                var atr = atrSum / 14;

                var verdict = 'HOLD / ACCUMULATE';
                var bannerClass = 'signal-banner sig-hold';
                var reason = '';
                var entry = current;
                var sl = current - (1.5 * atr);
                var t1 = current + (2.0 * atr);
                var t2 = current + (3.5 * atr);

                if (rsi <= 35) {
                  verdict = 'STRONG BUY (OVERSOLD)';
                  bannerClass = 'signal-banner sig-buy';
                  entry = current;
                  sl = current - (1.2 * atr);
                  t1 = current + (2.2 * atr);
                  t2 = current + (4.0 * atr);
                  reason = 'RSI is oversold at ' + rsi.toFixed(1) + ', indicating rebound potential. Enter near ' + fmt(entry) + ' with Stop-Loss at ' + fmt(sl) + '.';
                } else if (current > ema20 && rsi > 45 && rsi < 68) {
                  verdict = 'BUY (UPTREND)';
                  bannerClass = 'signal-banner sig-buy';
                  entry = (current + ema20) / 2;
                  sl = ema20 - (1.0 * atr);
                  t1 = current + (2.0 * atr);
                  t2 = current + (3.5 * atr);
                  reason = 'Price is above 20-EMA (' + fmt(ema20) + ') with healthy RSI (' + rsi.toFixed(1) + '). Pullback entry near ' + fmt(entry) + ' offers strong risk-reward.';
                } else if (rsi >= 70) {
                  verdict = 'SELL / BOOK PROFIT';
                  bannerClass = 'signal-banner sig-sell';
                  entry = ema20;
                  sl = current + (1.2 * atr);
                  t1 = ema20;
                  t2 = ema20 - (1.5 * atr);
                  reason = 'RSI is overbought at ' + rsi.toFixed(1) + '. Avoid buying at top; book partial profits or wait for pullback near ' + fmt(ema20) + '.';
                } else {
                  reason = 'Consolidating near 20-EMA (' + fmt(ema20) + ') with neutral RSI (' + rsi.toFixed(1) + '). Hold existing positions; fresh buy above ' + fmt(current + 0.5 * atr) + '.';
                }

                document.getElementById('dBanner').className = bannerClass;
                document.getElementById('dVerdict').innerText = verdict;
                document.getElementById('dIndicators').innerText = 'RSI: ' + rsi.toFixed(1) + ' | EMA: ' + fmt(ema20);
                document.getElementById('dEntry').innerText = fmt(entry);
                document.getElementById('dSL').innerText = fmt(sl);
                document.getElementById('dT1').innerText = fmt(t1);
                document.getElementById('dT2').innerText = fmt(t2);
                document.getElementById('dReason').innerText = reason;
              } catch (e) {
                document.getElementById('dVerdict').innerText = 'DATA ERROR';
              }

              document.getElementById('dNewsHeader').innerText = name.toUpperCase() + ' LATEST NEWS';
              var related = allNews.filter(function(n) {
                return n.title.toUpperCase().indexOf(sym) !== -1 || n.title.toUpperCase().indexOf(name.toUpperCase()) !== -1;
              });
              var showNews = related.length > 0 ? related.slice(0, 5) : allNews.slice(0, 4);
              document.getElementById('dNewsList').innerHTML = showNews.map(function(n) {
                return '<div class="news-card">' +
                  '<a href="' + n.url + '">' + n.title + '</a>' +
                  '<div class="news-meta">' + n.source_info.name + '</div>' +
                '</div>';
              }).join('');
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
            <div style="font-size:12px; color:#848E9C; margin-bottom:6px;">SWING &amp; POSITIONAL CALLS</div>
            <div class="row">
              <div><b>RELIANCE</b><br><small style="color:#848E9C;">Entry: 1280 | SL: 1245</small></div>
              <div style="text-align:right;"><span class="buy">BUY CALL</span><br><small>Exit: 1350</small></div>
            </div>
            <div class="row">
              <div><b>TCS</b><br><small style="color:#848E9C;">Entry: 4050 | SL: 3960</small></div>
              <div style="text-align:right;"><span class="buy">ACCUMULATE</span><br><small>Exit: 4220</small></div>
            </div>
            <div class="row" style="border:none;">
              <div><b>HDFCBANK</b><br><small style="color:#848E9C;">Entry: 1715 | SL: 1680</small></div>
              <div style="text-align:right;"><span class="tag">HOLD / WATCH</span><br><small>Exit: 1810</small></div>
            </div>
          </div>
          <div class="card">
            <div style="font-size:12px; color:#848E9C; margin-bottom:8px;">SENSEX / NIFTY CHART</div>
            <div id="tv_stocks" style="height:260px;"></div>
          </div>
          <div class="card">
            <div style="font-size:12px; color:#848E9C; margin-bottom:6px;">INDIAN MARKET NEWS</div>
            <div id="stock_news">Loading market news...</div>
          </div>
          <script src="https://s3.tradingview.com/tv.js"></script>
          <script>
            new TradingView.widget({
              "autosize": true,
              "symbol": "BSE:SENSEX",
              "interval": "D",
              "timezone": "Asia/Kolkata",
              "theme": "dark",
              "style": "1",
              "container_id": "tv_stocks"
            });
            fetch('https://api.rss2json.com/v1/api.json?rss_url=https://news.google.com/rss/search?q=Indian+stock+market+NSE+BSE&hl=en-IN&gl=IN&ceid=IN:en')
              .then(function(r) { return r.json(); })
              .then(function(data) {
                document.getElementById('stock_news').innerHTML = (data.items || []).slice(0, 6).map(function(i) {
                  return '<div style="padding:8px 0;border-bottom:1px solid #2B3139;"><a href="' + i.link + '">' + i.title + '</a></div>';
                }).join('');
              });
          </script>
        </body>
        </html>
        """.trimIndent()
        webView.loadDataWithBaseURL("https://tradingview.com", html, "text/html", "UTF-8", null)
    }
}
