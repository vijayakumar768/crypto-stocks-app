package com.app.cryptostocks

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private val channelId = "crypto_alerts"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#0B0E11")
        window.navigationBarColor = Color.parseColor("#12161C")
        createNotificationChannel()
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#0B0E11")); layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT) }
        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true; settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            addJavascriptInterface(AndroidAlerts(), "AndroidAlerts")
        }
        val navColors = ColorStateList(arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf(-android.R.attr.state_checked)), intArrayOf(Color.parseColor("#F0B90B"), Color.parseColor("#848E9C")))
        val bottomNav = BottomNavigationView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setBackgroundColor(Color.parseColor("#12161C")); itemIconTintList = navColors; itemTextColor = navColors
            menu.add(0, 1, 0, "Market").setIcon(android.R.drawable.ic_menu_compass)
            menu.add(0, 2, 1, "Signals").setIcon(android.R.drawable.ic_menu_search)
            menu.add(0, 3, 2, "Pump.fun").setIcon(android.R.drawable.ic_menu_share)
        }
        bottomNav.setOnItemSelectedListener { item ->
            val tab = when(item.itemId) { 1 -> "market"; 2 -> "signals"; else -> "pump" }
            webView.evaluateJavascript("switchTab('$tab')", null); true
        }
        root.addView(webView); root.addView(bottomNav); setContentView(root)
        loadCryptoProApp()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = android.app.NotificationChannel(channelId, "Crypto market alerts", android.app.NotificationManager.IMPORTANCE_HIGH).apply { description = "BUY setup, pump and dump alerts" }
            getSystemService(android.app.NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    inner class AndroidAlerts {
        @JavascriptInterface fun notify(title: String, message: String) {
            runOnUiThread {
                if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this@MainActivity, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return@runOnUiThread
                val notification = NotificationCompat.Builder(this@MainActivity, channelId)
                    .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(title).setContentText(message)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(message)).setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build()
                try { NotificationManagerCompat.from(this@MainActivity).notify((title + message).hashCode(), notification) } catch (_: Exception) { }
            }
        }
    }

    override fun onBackPressed() {
        webView.evaluateJavascript("handleAndroidBack()") { handled ->
            if (handled != "true") super.onBackPressed()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun loadCryptoProApp() {
        val html = """
<!DOCTYPE html><html><head><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<style>
*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}body{font-family:Arial,sans-serif;background:#0B0E11;color:#EAECEF;margin:0;padding:14px 14px 25px}.brand{font-size:20px;font-weight:800;color:#F0B90B}.top{display:flex;justify-content:space-between;align-items:center;margin-bottom:12px}.card,.row,.metric{background:#161A1E;border:1px solid #262C36;border-radius:12px;padding:12px;margin-bottom:9px}.metrics{display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-bottom:12px}.label{font-size:10px;color:#848E9C;font-weight:700}.value{font-size:15px;font-weight:800;margin-top:4px}.search{width:100%;padding:11px;border-radius:10px;border:1px solid #2B3139;background:#161A1E;color:white;margin-bottom:10px}.pills{display:flex;gap:6px;overflow:auto;margin-bottom:12px}.pill{background:#1E2329;color:#848E9C;border:1px solid #2B3139;padding:7px 12px;border-radius:20px;font-size:12px;white-space:nowrap}.pill.active{color:#F0B90B;border-color:#F0B90B}.row{display:flex;justify-content:space-between;align-items:center;gap:8px}.sym{font-weight:700}.sub{color:#848E9C;font-size:11px;margin-top:4px}.pos{color:#0ECB81;font-weight:700}.neg{color:#F6465D;font-weight:700}.btn{background:#2B3139;color:#EAECEF;border:0;padding:8px 12px;border-radius:8px;font-weight:700}.gold{background:#F0B90B;color:#0B0E11}.modal{display:none;position:fixed;inset:0;background:#0B0E11;z-index:999;overflow-y:auto;padding:14px}.grid{display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-bottom:10px}.tf{background:#161A1E;border:1px solid #252A32;padding:9px;border-radius:8px;text-align:center}.addr{word-break:break-all;font-size:12px;color:#B7BDC6;line-height:1.5}.tokenrow{cursor:pointer}.section{font-size:11px;color:#848E9C;font-weight:bold;margin:14px 0 8px}.buy{color:#0ECB81}.warning{color:#F0B90B}
</style></head><body>
<div id="tab-market"><div class="top"><div class="brand">CRYPTO TERMINAL PRO</div><button class="btn" id="currToggle" onclick="toggleCurrency()">USD ($)</button></div>
<div class="metrics"><div class="metric"><div class="label">FEAR & GREED</div><div class="value warning" id="fng">Loading...</div></div><div class="metric"><div class="label">MARKET PAIRS</div><div class="value buy" id="marketMeta">--</div></div></div>
<input class="search" id="search" placeholder="Search crypto (BTC, SOL, PEPE...)" oninput="renderMarket()"><div class="pills"><div class="pill active" id="p-all" onclick="setFilter('all')">Top Volume</div><div class="pill" id="p-gainers" onclick="setFilter('gainers')">Gainers</div><div class="pill" id="p-losers" onclick="setFilter('losers')">Losers</div><div class="pill" id="p-whale" onclick="setFilter('whale')">Volume Spike</div></div><div id="coinList">Loading Binance market...</div></div>
<div id="tab-signals" style="display:none"><div class="top"><div class="brand">MULTI-TF SCANNER</div><button class="btn gold" onclick="runScanner()">Rescan</button></div><div class="card sub">15m, 1h, 4h and 1d trend + RSI screening. Signals are informational, not financial advice.</div><div id="scannerList">Tap Rescan...</div></div>
<div id="tab-pump" style="display:none"><div class="top"><div class="brand">PUMP.FUN SCANNER</div><button class="btn gold" onclick="loadPump()">Refresh</button></div><div class="card sub">Solana token discovery via public DexScreener data. Newly surfaced tokens may not all originate on Pump.fun; source filtering is best-effort.</div><div class="pills"><div class="pill active" id="pump-new" onclick="pumpFilter='new';pumpFilterUI();renderPump()">Latest</div><div class="pill" id="pump-vol" onclick="pumpFilter='vol';pumpFilterUI();renderPump()">Volume</div><div class="pill" id="pump-gain" onclick="pumpFilter='gain';pumpFilterUI();renderPump()">Gainers</div></div><div id="pumpList">Loading token feed...</div></div>
<div id="detailModal" class="modal"><div class="top"><button class="btn" onclick="closeDetail()">← Back</button><span class="warning" id="dFunding"></span></div><div class="top"><div><div class="brand" id="dTitle">Coin</div><div class="sub" id="dVol"></div></div><div class="value" id="dPrice"></div></div><div class="card"><div class="label">MULTI-TIMEFRAME SIGNAL</div><div class="value" id="dVerdict">Loading</div><div class="sub" id="dIndicators"></div></div><div class="grid"><div class="tf"><div class="label">15M</div><div id="tf15m">--</div></div><div class="tf"><div class="label">1H</div><div id="tf1h">--</div></div><div class="tf"><div class="label">4H</div><div id="tf4h">--</div></div><div class="tf"><div class="label">1D</div><div id="tf1d">--</div></div></div><div class="grid"><div class="metric"><div class="label">7D LOW / HIGH</div><div class="value" id="dWeekRange">--</div></div><div class="metric"><div class="label">30D LOW / HIGH</div><div class="value" id="dMonthRange">--</div></div></div><div class="grid"><div class="metric"><div class="label">INDICATIVE ENTRY</div><div class="value" id="dEntry">--</div></div><div class="metric"><div class="label">INDICATIVE SL</div><div class="value neg" id="dSL">--</div></div><div class="metric"><div class="label">TARGET 1</div><div class="value buy" id="dT1">--</div></div><div class="metric"><div class="label">TARGET 2</div><div class="value buy" id="dT2">--</div></div></div><div id="tvContainer" style="height:300px;border-radius:12px;overflow:hidden;margin:12px 0"></div><button class="btn" style="width:100%" onclick="closeDetail()">Close details</button></div>
<div id="pumpModal" class="modal"><div class="top"><button class="btn" onclick="closePumpDetail()">← Back</button><span class="warning">SOLANA TOKEN</span></div><div class="brand" id="ptName">Token</div><div class="sub" id="ptSymbol"></div><div class="card"><div class="label">TOKEN MINT / CONTRACT ADDRESS</div><div class="addr" id="ptAddress"></div><button class="btn gold" style="width:100%;margin-top:10px" onclick="copyAddress()">▣ Copy token address</button></div><div class="grid"><div class="metric"><div class="label">PRICE</div><div class="value" id="ptPrice">--</div></div><div class="metric"><div class="label">MARKET CAP</div><div class="value" id="ptCap">--</div></div><div class="metric"><div class="label">LIQUIDITY</div><div class="value" id="ptLiquidity">--</div></div><div class="metric"><div class="label">24H VOLUME</div><div class="value" id="ptVolume">--</div></div><div class="metric"><div class="label">24H CHANGE</div><div class="value" id="ptChange">--</div></div><div class="metric"><div class="label">PAIR / DEX</div><div class="value" id="ptDex">--</div></div></div><div class="card"><div class="label">LINKS</div><div id="ptLinks"></div></div><button class="btn" style="width:100%" onclick="closePumpDetail()">Close</button></div>
<script src="https://s3.tradingview.com/tv.js"></script><script>
var allCoins=[],priceMap={},activeFilter='all',useINR=false,inrRate=84.5,selectedSym='BTC',pumpTokens=[],pumpFilter='new',alertSeen={};
function fmt(v){if(v==null||!isFinite(v))return '--';var x=useINR?v*inrRate:v,s=useINR?'₹':'$';if(x>=1000)return s+x.toLocaleString('en-US',{maximumFractionDigits:2});if(x>=1)return s+x.toFixed(3);if(x>=.01)return s+x.toFixed(5);return s+x.toFixed(8)}
function switchTab(n){closeDetail();closePumpDetail();['market','signals','pump'].forEach(t=>document.getElementById('tab-'+t).style.display=t===n?'block':'none');if(n==='signals')runScanner();if(n==='pump')loadPump()}
function handleAndroidBack(){if(document.getElementById('pumpModal').style.display==='block'){closePumpDetail();return true}if(document.getElementById('detailModal').style.display==='block'){closeDetail();return true}if(document.getElementById('tab-market').style.display!=='block'){switchTab('market');return true}return false}
function toggleCurrency(){useINR=!useINR;document.getElementById('currToggle').innerText=useINR?'INR (₹)':'USD ($)';renderMarket()}
function setFilter(f){activeFilter=f;['all','gainers','losers','whale'].forEach(x=>document.getElementById('p-'+x).className='pill'+(x===f?' active':''));renderMarket()}
async function loadFNG(){try{var d=(await(await fetch('https://api.alternative.me/fng/')).json()).data[0];document.getElementById('fng').innerText=d.value+'/100 '+d.value_classification}catch(e){document.getElementById('fng').innerText='Unavailable'}}
async function loadAllCoins(){try{var data=await(await fetch('https://data-api.binance.vision/api/v3/ticker/24hr')).json();var pairs=data.filter(x=>x.symbol.endsWith('USDT')&&!/UPUSDT|DOWNUSDT|BULLUSDT|BEARUSDT/.test(x.symbol)&&parseFloat(x.quoteVolume)>400000);pairs.sort((a,b)=>parseFloat(b.quoteVolume)-parseFloat(a.quoteVolume));allCoins=pairs.map(x=>{var s=x.symbol.replace('USDT',''),v=parseFloat(x.quoteVolume),ch=parseFloat(x.priceChangePercent),o={sym:s,price:parseFloat(x.lastPrice),change:ch,vol:v,whale:v>45000000&&Math.abs(ch)>4.5};priceMap[s]=o;return o});document.getElementById('marketMeta').innerText=allCoins.length+' pairs';renderMarket();detectMarketAlerts()}catch(e){document.getElementById('coinList').innerHTML='<div class="card">Market feed unavailable.</div>'}}
function renderMarket(){var q=document.getElementById('search').value.trim().toUpperCase(),list=allCoins.slice();if(q)list=list.filter(c=>c.sym.includes(q));else{if(activeFilter==='gainers')list.sort((a,b)=>b.change-a.change);if(activeFilter==='losers')list.sort((a,b)=>a.change-b.change);if(activeFilter==='whale')list=list.filter(c=>c.whale);list=list.slice(0,90)}document.getElementById('coinList').innerHTML=list.map(c=>`<div class="row" onclick="openCoin('${c.sym}')"><div><div class="sym">${c.sym}/USDT ${c.whale?'<span class=warning>VOL SPIKE</span>':''}</div><div class="sub">24h volume $${(c.vol/1e6).toFixed(1)}M</div></div><div style="text-align:right"><div class="sym">${fmt(c.price)}</div><div class="${c.change>=0?'pos':'neg'}">${c.change>=0?'+':''}${c.change.toFixed(2)}%</div></div></div>`).join('')||'<div class="card">No matches.</div>'}
function calcRSI(c,p){if(c.length<=p)return 50;var g=0,l=0;for(var i=c.length-p;i<c.length;i++){var d=c[i]-c[i-1];if(d>0)g+=d;else l-=d}return l===0?100:100-100/(1+g/l)}
async function getTFBias(s,tf){var k=await(await fetch('https://data-api.binance.vision/api/v3/klines?symbol='+s+'USDT&interval='+tf+'&limit=30')).json(),c=k.map(x=>parseFloat(x[4])),cur=c[c.length-1],avg=c.slice(-20).reduce((a,b)=>a+b,0)/20,r=calcRSI(c,14);return{bull:cur>avg&&r>48,rsi:r,ema:avg,cur:cur,klines:k}}
async function runScanner(){var box=document.getElementById('scannerList');box.innerHTML='<div class="card">Scanning timeframes...</div>';var targets=['BTC','ETH','SOL','XRP','BNB','SUI','DOGE','AVAX','LINK','ADA','LTC','TRX','DOT','NEAR','APT'],h='';for(var s of targets){try{var r=await Promise.all(['15m','1h','4h','1d'].map(t=>getTFBias(s,t))),b=r.filter(x=>x.bull).length,signal=b>=3?'BUY SETUP '+b+'/4':b<=1?'BEARISH':'NEUTRAL',col=b>=3?'pos':b<=1?'neg':'warning';h+=`<div class="row" onclick="openCoin('${s}')"><div><div class="sym">${s}/USDT ${fmt(priceMap[s]?.price)}</div><div class="sub">15M ${r[0].bull?'↑':'↓'} · 1H ${r[1].bull?'↑':'↓'} · 4H ${r[2].bull?'↑':'↓'} · 1D ${r[3].bull?'↑':'↓'}</div></div><div class="${col}">${signal}</div></div>`;if(b>=3)sendAlertOnce('BUY-'+s,'BUY setup: '+s+'/USDT','3 or more timeframes bullish')}catch(e){}}box.innerHTML=h||'<div class="card">Scanner unavailable.</div>'}
async function openCoin(s){selectedSym=s;var m=document.getElementById('detailModal');m.style.display='block';document.getElementById('dTitle').innerText=s+'/USDT';document.getElementById('dPrice').innerText=fmt(priceMap[s]?.price);document.getElementById('dVerdict').innerText='Scanning...';document.getElementById('tvContainer').innerHTML='';try{new TradingView.widget({autosize:true,symbol:'BINANCE:'+s+'USDT',interval:'60',timezone:'Asia/Kolkata',theme:'dark',style:'1',container_id:'tvContainer'})}catch(e){}try{var t=await Promise.all(['15m','1h','4h','1d'].map(x=>getTFBias(s,x))),bull=t.filter(x=>x.bull).length;['tf15m','tf1h','tf4h','tf1d'].forEach((id,i)=>document.getElementById(id).innerText=(t[i].bull?'BULL':'BEAR')+' RSI '+t[i].rsi.toFixed(0));var r=t[1],cur=priceMap[s]?.price||r.cur,atr=r.klines.slice(-14).reduce((a,k)=>a+parseFloat(k[2])-parseFloat(k[3]),0)/14;document.getElementById('dVerdict').innerText=bull>=3?'BUY SETUP ('+bull+'/4)':bull<=1?'BEARISH':'NEUTRAL';document.getElementById('dIndicators').innerText='RSI '+r.rsi.toFixed(1)+' · SMA20 '+fmt(r.ema);var daily=t[3].klines,lo=Math.min(...daily.map(k=>parseFloat(k[3]))),hi=Math.max(...daily.map(k=>parseFloat(k[2]))),w=daily.slice(-7),wlo=Math.min(...w.map(k=>parseFloat(k[3]))),whi=Math.max(...w.map(k=>parseFloat(k[2])));document.getElementById('dWeekRange').innerText=fmt(wlo)+' - '+fmt(whi);document.getElementById('dMonthRange').innerText=fmt(lo)+' - '+fmt(hi);document.getElementById('dEntry').innerText=fmt(cur);document.getElementById('dSL').innerText=fmt(cur-1.5*atr);document.getElementById('dT1').innerText=fmt(cur+2*atr);document.getElementById('dT2').innerText=fmt(cur+3.5*atr);document.getElementById('dVol').innerText='24h volume: $'+((priceMap[s]?.vol||0)/1e6).toFixed(2)+'M'}catch(e){document.getElementById('dVerdict').innerText='Data unavailable'}}
function closeDetail(){document.getElementById('detailModal').style.display='none'}
function sendAlertOnce(k,t,m){if(alertSeen[k])return;alertSeen[k]=1;try{if(window.AndroidAlerts)AndroidAlerts.notify(t,m)}catch(e){}}
function detectMarketAlerts(){allCoins.forEach(c=>{if(c.whale)sendAlertOnce('vol-'+c.sym,'Volume spike: '+c.sym+'/USDT','24h volume and price movement are unusually high');if(c.change>=8)sendAlertOnce('pump-'+c.sym,'Pump alert: '+c.sym+'/USDT','24h change +'+c.change.toFixed(1)+'%');if(c.change<=-8)sendAlertOnce('dump-'+c.sym,'Dump alert: '+c.sym+'/USDT','24h change '+c.change.toFixed(1)+'%')})}
function pumpFilterUI(){['new','vol','gain'].forEach(x=>document.getElementById('pump-'+x).className='pill'+(pumpFilter===x?' active':''))}
async function loadPump(){var el=document.getElementById('pumpList');el.innerHTML='<div class="card">Fetching Solana tokens...</div>';try{var prof=await(await fetch('https://api.dexscreener.com/token-profiles/latest/v1')).json(),sol=prof.filter(x=>x.chainId==='solana').slice(0,60),results=await Promise.all(sol.map(x=>fetch('https://api.dexscreener.com/latest/dex/tokens/'+x.tokenAddress).then(r=>r.json()).catch(()=>null)));pumpTokens=[];results.forEach((d,i)=>{if(!d||!d.pairs)return;var p=d.pairs.filter(x=>x.chainId==='solana').sort((a,b)=>(b.volume?.h24||0)-(a.volume?.h24||0))[0];if(p){p.tokenAddress=sol[i].tokenAddress;pumpTokens.push(p)}});pumpTokens.sort((a,b)=>(b.pairCreatedAt||0)-(a.pairCreatedAt||0));renderPump()}catch(e){el.innerHTML='<div class="card">Pump.fun feed failed. API/network may be unavailable. Try refresh.</div>'}}
function renderPump(){var a=pumpTokens.slice();if(pumpFilter==='vol')a.sort((x,y)=>(y.volume?.h24||0)-(x.volume?.h24||0));if(pumpFilter==='gain')a.sort((x,y)=>(y.priceChange?.h24||0)-(x.priceChange?.h24||0));document.getElementById('pumpList').innerHTML=a.slice(0,50).map((p,i)=>{var name=p.baseToken?.name||'Token',sym=p.baseToken?.symbol||'?',ch=p.priceChange?.h24||0,addr=p.tokenAddress||p.baseToken?.address||'';return `<div class="row tokenrow" onclick="openPumpDetail(${i},'${encodeURIComponent(addr)}')"><div><div class="sym">${esc(name)} (${esc(sym)})</div><div class="sub">${esc(p.dexId||'DEX')} · $${compact(p.volume?.h24||0)} volume</div></div><div style="text-align:right"><div class="sym">${priceFmt(p.priceUsd)}</div><div class="${ch>=0?'pos':'neg'}">${ch>=0?'+':''}${ch.toFixed(2)}%</div></div></div>`}).join('')||'<div class="card">No tokens found.</div>'}
function openPumpDetail(idx,encoded){var addr=decodeURIComponent(encoded),p=pumpTokens.find(x=>(x.tokenAddress||x.baseToken?.address)===addr);if(!p)return;document.getElementById('pumpModal').style.display='block';document.getElementById('ptName').innerText=p.baseToken?.name||'Token';document.getElementById('ptSymbol').innerText=p.baseToken?.symbol||'';document.getElementById('ptAddress').innerText=addr;document.getElementById('ptPrice').innerText=priceFmt(p.priceUsd);document.getElementById('ptCap').innerText=compact(p.marketCap||p.fdv||0);document.getElementById('ptLiquidity').innerText=compact(p.liquidity?.usd||0);document.getElementById('ptVolume').innerText=compact(p.volume?.h24||0);var ch=p.priceChange?.h24||0;document.getElementById('ptChange').innerText=(ch>=0?'+':'')+ch.toFixed(2)+'%';document.getElementById('ptDex').innerText=p.dexId||'DEX';document.getElementById('ptLinks').innerHTML=`<a style="color:#F0B90B" href="${p.url||'https://dexscreener.com/solana/'+addr}" target="_blank">DexScreener</a> · <a style="color:#F0B90B" href="https://pump.fun/coin/${addr}" target="_blank">Pump.fun</a> · <a style="color:#F0B90B" href="https://solscan.io/token/${addr}" target="_blank">Solscan</a>`;if(ch>=25)sendAlertOnce('pumpfun-pump-'+addr,'Pump.fun momentum: '+(p.baseToken?.symbol||'token'),'24h change +'+ch.toFixed(1)+'%');if(ch<=-25)sendAlertOnce('pumpfun-dump-'+addr,'Pump.fun dump: '+(p.baseToken?.symbol||'token'),'24h change '+ch.toFixed(1)+'%')}
function closePumpDetail(){document.getElementById('pumpModal').style.display='none'}function copyAddress(){var a=document.getElementById('ptAddress').innerText;if(navigator.clipboard&&navigator.clipboard.writeText)navigator.clipboard.writeText(a).then(()=>alert('Token address copied')).catch(()=>fallbackCopy(a));else fallbackCopy(a)}function fallbackCopy(a){var x=document.createElement('textarea');x.value=a;document.body.appendChild(x);x.select();document.execCommand('copy');x.remove();alert('Token address copied')}
function esc(s){return String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}function compact(v){if(v>=1e9)return '$'+(v/1e9).toFixed(2)+'B';if(v>=1e6)return '$'+(v/1e6).toFixed(2)+'M';if(v>=1e3)return '$'+(v/1e3).toFixed(1)+'K';return '$'+v.toFixed(2)}function priceFmt(v){var n=parseFloat(v);if(!isFinite(n))return '--';if(n>=1)return '$'+n.toFixed(4);return '$'+n.toFixed(8)}
loadFNG();loadAllCoins();setInterval(loadAllCoins,12000);setInterval(()=>{if(document.getElementById('tab-pump').style.display!=='none')loadPump()},60000);
</script></body></html>
""".trimIndent()
        webView.loadDataWithBaseURL("https://dexscreener.com", html, "text/html", "UTF-8", null)
    }
}
