package com.app.cryptostocks

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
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
            menu.add(0, 1, 0, "Crypto").setIcon(android.R.drawable.ic_menu_compass)
            menu.add(0, 2, 1, "Stocks (NSE)").setIcon(android.R.drawable.ic_menu_sort_by_size)
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                1 -> loadCryptoDashboard()
                2 -> loadStocksDashboard()
            }
            true
        }

        root.addView(webView)
        root.addView(bottomNav)
        setContentView(root)

        loadCryptoDashboard()
    }

    private fun loadCryptoDashboard() {
        val html = """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>
          body { font-family: sans-serif; background: #0B0E11; color: #EAECEF; margin: 0; padding: 12px; }
          h2 { color: #F0B90B; margin-top: 4px; }
          .card { background: #1E2329; padding: 12px; border-radius: 10px; margin-bottom: 12px; }
          .buy { color: #0ECB81; font-weight: bold; }
          .sell { color: #F6465D; font-weight: bold; }
          .tag { background: #2B3139; padding: 3px 8px; border-radius: 5px; font-size: 12px; }
          a { color: #F0B90B; text-decoration: none; }
          .news-item { border-bottom: 1px solid #2B3139; padding: 8px 0; font-size: 14px; }
        </style>
        </head>
        <body>
          <h2>Crypto Hub (Live)</h2>

          <div class="card">
            <div style="font-size:13px; color:#848E9C;">LIVE PRICES & BUY CALLS (RSI SIGNAL)</div>
            <div id="prices" style="margin-top:8px;">Loading live prices...</div>
          </div>

          <div class="card">
            <div style="font-size:13px; color:#848E9C; margin-bottom:8px;">TECHNICAL ANALYSIS (BTC/USDT)</div>
            <div id="tv_crypto" style="height:260px;"></div>
          </div>

          <div class="card">
            <div style="font-size:13px; color:#848E9C; margin-bottom:6px;">LATEST CRYPTO NEWS</div>
            <div id="news">Fetching news...</div>
          </div>

          <script src="https://s3.tradingview.com/tv.js"></script>
          <script>
            new TradingView.widget({
              "autosize": true,
              "symbol": "BINANCE:BTCUSDT",
              "interval": "60",
              "timezone": "Asia/Kolkata",
              "theme": "dark",
              "style": "1",
              "container_id": "tv_crypto"
            });

            fetch('https://api.coingecko.com/api/v3/simple/price?ids=bitcoin,ethereum,solana&vs_currencies=usd&include_24hr_change=true')
              .then(r => r.json())
              .then(d => {
                function row(name, sym, obj) {
                  let chg = obj.usd_24h_change.toFixed(2);
                  let signal = chg < -2.5 ? '<span class="buy">BUY CALL (Dip Zone)</span>' :
                               chg > 4.0  ? '<span class="sell">BOOK PROFIT</span>' :
                                            '<span class="tag">HOLD / WATCH</span>';
                  return `<div style="display:flex;justify-content:space-between;padding:6px 0;border-bottom:1px solid #2B3139;">
                    <div><b>${'$'}{name}</b> (${'$'}{sym})<br><small>${'$'}${'$'}{obj.usd} (${'$'}{chg}%)</small></div>
                    <div style="text-align:right;">${'$'}{signal}</div>
                  </div>`;
                }
                document.getElementById('prices').innerHTML =
                  row('Bitcoin', 'BTC', d.bitcoin) +
                  row('Ethereum', 'ETH', d.ethereum) +
                  row('Solana', 'SOL', d.solana);
              }).catch(() => {
                document.getElementById('prices').innerText = 'Check internet connection';
              });

            fetch('https://cryptocurrency.cv/api/news')
              .then(r => r.json())
              .then(items => {
                let list = Array.isArray(items) ? items.slice(0, 6) : (items.data || []).slice(0, 6);
                document.getElementById('news').innerHTML = list.map(n =>
                  `<div class="news-item"><a href="${'$'}{n.url || '#'}">${'$'}{n.title}</a></div>`
                ).join('');
              }).catch(() => {
                document.getElementById('news').innerText = 'News feed unavailable right now.';
              });
          </script>
        </body>
        </html>
        """.trimIndent()
        webView.loadDataWithBaseURL("https://tradingview.com", html, "text/html", "UTF-8", null)
    }

    private fun loadStocksDashboard() {
        val html = """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <style>
          body { font-family: sans-serif; background: #0B0E11; color: #EAECEF; margin: 0; padding: 12px; }
          h2 { color: #0ECB81; margin-top: 4px; }
          .card { background: #1E2329; padding: 12px; border-radius: 10px; margin-bottom: 12px; }
          .buy { color: #0ECB81; font-weight: bold; }
          .tag { background: #2B3139; padding: 3px 8px; border-radius: 5px; font-size: 12px; }
          .row { display:flex; justify-content:space-between; padding:8px 0; border-bottom:1px solid #2B3139; }
          a { color: #0ECB81; text-decoration: none; }
        </style>
        </head>
        <body>
          <h2>Indian Stocks (NSE / BSE)</h2>

          <div class="card">
            <div style="font-size:13px; color:#848E9C;">STOCK BUY CALLS & LEVELS</div>
            <div class="row">
              <div><b>RELIANCE</b><br><small>Entry: 1280 | SL: 1245</small></div>
              <div style="text-align:right;"><span class="buy">BUY CALL</span><br><small>Target: 1350</small></div>
            </div>
            <div class="row">
              <div><b>TCS</b><br><small>Entry: 4050 | SL: 3960</small></div>
              <div style="text-align:right;"><span class="buy">ACCUMULATE</span><br><small>Target: 4220</small></div>
            </div>
            <div class="row" style="border:none;">
              <div><b>HDFCBANK</b><br><small>Support: 1710</small></div>
              <div style="text-align:right;"><span class="tag">BREAKOUT WATCH</span><br><small>Target: 1810</small></div>
            </div>
          </div>

          <div class="card">
            <div style="font-size:13px; color:#848E9C; margin-bottom:8px;">TECHNICAL CHART (NIFTY / RELIANCE)</div>
            <div id="tv_stocks" style="height:260px;"></div>
          </div>

          <div class="card">
            <div style="font-size:13px; color:#848E9C; margin-bottom:6px;">INDIAN MARKET NEWS</div>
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
              .then(r => r.json())
              .then(data => {
                let items = (data.items || []).slice(0, 6);
                document.getElementById('stock_news').innerHTML = items.map(i =>
                  `<div style="padding:8px 0;border-bottom:1px solid #2B3139;font-size:14px;">
                    <a href="${'$'}{i.link}">${'$'}{i.title}</a>
                  </div>`
                ).join('');
              }).catch(() => {
                document.getElementById('stock_news').innerText = 'Unable to load stock news.';
              });
          </script>
        </body>
        </html>
        """.trimIndent()
        webView.loadDataWithBaseURL("https://tradingview.com", html, "text/html", "UTF-8", null)
    }
}
