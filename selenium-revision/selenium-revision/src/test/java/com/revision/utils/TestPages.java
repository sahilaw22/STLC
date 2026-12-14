package com.revision.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Self-contained practice pages served as data: URLs. They need NO internet and never change,
 * so the examples that use them are deterministic.
 */
public final class TestPages {

    private TestPages() {}

    public static String dataUrl(String html) {
        return "data:text/html;charset=utf-8;base64,"
                + Base64.getEncoder().encodeToString(html.getBytes(StandardCharsets.UTF_8));
    }

    // ------------------------------------------------------------------ form
    public static final String FORM = dataUrl("""
            <html><head><title>Practice Form</title>
            <style>#styled{color:rgb(255,0,0);font-size:20px}</style></head><body>
            <h1 id="heading">Practice Form</h1>
            <form id="f" onsubmit="document.getElementById('out').textContent='submitted:'+document.getElementById('name').value; return false;">
              <input id="name" name="name" type="text" placeholder="Your name" value="">
              <input id="disabled" type="text" disabled value="cannot edit">
              <input id="agree" type="checkbox" checked> agree
              <input id="male" name="g" type="radio" value="male"> male
              <input id="female" name="g" type="radio" value="female"> female
              <textarea id="notes"></textarea>
              <select id="country">
                <option value="in">India</option><option value="us">USA</option><option value="uk">UK</option>
              </select>
              <button id="send" type="submit">Send</button>
            </form>
            <p id="styled">Styled text</p>
            <div id="hidden" style="display:none">hidden text</div>
            <div id="out"></div>
            </body></html>
            """);

    // ----------------------------------------------------------------- waits
    public static final String DELAYED = dataUrl("""
            <html><head><title>Delayed Page</title></head><body>
            <h1>Waits Practice</h1>
            <button id="show" onclick="later(function(){document.getElementById('finish').style.display='block';})">Show after 2s</button>
            <div id="finish" style="display:none">Hello World!</div>
            <button id="add" onclick="later(function(){var p=document.createElement('p');p.id='late';p.textContent='Added late';document.body.appendChild(p);})">Add after 2s</button>
            <p id="temp">Temporary</p>
            <button id="remove" onclick="later(function(){var t=document.getElementById('temp');t.parentNode.removeChild(t);})">Remove after 2s</button>
            <input id="field" type="text" disabled>
            <button id="enable" onclick="later(function(){document.getElementById('field').disabled=false;})">Enable after 2s</button>
            <p id="status">Loading</p>
            <button id="change" onclick="later(function(){document.getElementById('status').textContent='Done';})">Change text</button>
            <div id="box"><span id="item">v1</span></div>
            <button id="rerender" onclick="rerender()">Re-render</button>
            <script>
              function later(f){ setTimeout(f, 2000); }
              function rerender(){
                var b=document.getElementById('box'); b.innerHTML='';
                var s=document.createElement('span'); s.id='item'; s.textContent='v2'; b.appendChild(s);
              }
            </script>
            </body></html>
            """);

    // ----------------------------------------------------------------- mouse
    public static final String MOUSE = dataUrl("""
            <html><head><title>Mouse Practice</title>
            <style>
              .box{display:inline-block;width:140px;height:60px;border:1px solid #444;margin:8px;text-align:center;line-height:60px}
              #drag{position:absolute;left:50px;top:300px;width:80px;height:80px;background:#4a90d9;user-select:none}
            </style></head><body>
            <div class="box" id="hover">Hover me</div>
            <div class="box" id="dbl">Double click me</div>
            <div class="box" id="ctx">Right click me</div>
            <div class="box" id="press">Press and hold</div>
            <p id="out">idle</p>
            <div id="drag">drag</div>
            <div style="height:2500px"></div>
            <p id="bottom">bottom marker</p>
            <script>
              function log(m){ document.getElementById('out').textContent=m; }
              document.getElementById('hover').addEventListener('mouseover', function(){ log('hover'); });
              document.getElementById('dbl').addEventListener('dblclick', function(){ log('double'); });
              document.getElementById('ctx').addEventListener('contextmenu', function(e){ e.preventDefault(); log('context'); });
              document.getElementById('press').addEventListener('mousedown', function(){ log('down'); });
              document.getElementById('press').addEventListener('mouseup', function(){ log('up'); });
              var drag=document.getElementById('drag'), dragging=false, ox=0, oy=0;
              drag.addEventListener('mousedown', function(e){ dragging=true; ox=e.clientX-drag.offsetLeft; oy=e.clientY-drag.offsetTop; });
              document.addEventListener('mousemove', function(e){ if(dragging){ drag.style.left=(e.clientX-ox)+'px'; drag.style.top=(e.clientY-oy)+'px'; } });
              document.addEventListener('mouseup', function(){ dragging=false; });
            </script>
            </body></html>
            """);

    // -------------------------------------------------------------- keyboard
    public static final String KEYBOARD = dataUrl("""
            <html><head><title>Keyboard Practice</title></head><body>
            <input id="t" type="text" onkeydown="document.getElementById('key').textContent=event.key">
            <p id="key"></p>
            </body></html>
            """);

    // ------------------------------------------------------------ javascript
    public static final String JS = dataUrl("""
            <html><head><title>JS Practice</title></head><body>
            <h1 id="top">Top of page</h1>
            <div style="position:relative;display:inline-block">
              <button id="covered" onclick="document.getElementById('res').textContent='clicked'">Covered button</button>
              <div style="position:absolute;top:0;left:0;right:0;bottom:0"></div>
            </div>
            <input id="inp" type="text">
            <p id="res"></p>
            <div style="height:3000px"></div>
            <p id="bottom">Bottom of page</p>
            </body></html>
            """);

    // -------------------------------------------------------------- locators
    public static final String LOCATORS = dataUrl("""
            <html><head><title>Locator Practice</title></head><body>
            <div id="container" class="wrapper main">
              <h2 class="title">Products</h2>
              <ul id="list">
                <li class="item first" data-id="a1">Apple</li>
                <li class="item" data-id="b2">Banana</li>
                <li class="item last" data-id="c3">Cherry</li>
              </ul>
              <table id="t">
                <tr><th>Name</th><th>Price</th></tr>
                <tr><td>Pen</td><td>10</td></tr>
                <tr><td>Book</td><td>50</td></tr>
              </table>
              <label for="user">User</label> <input id="user" name="user" type="text" class="field req"><br><br>
              <label for="pass">Pass</label> <input id="pass" name="pass" type="password" class="field"><br><br>
              <a href="/products/list.html" id="link1">Go to list</a>
              <a href="https://example.com/docs" title="Documentation page">Docs</a>
              <button type="button" id="btn-save" class="btn primary">Save</button>
              <button type="button" class="btn">Cancel</button>
            </div>
            </body></html>
            """);

    // ------------------------------------------------------------ shadow dom
    public static final String SHADOW = dataUrl("""
            <html><head><title>Shadow DOM</title></head><body>
            <div id="host"></div>
            <script>
              var root = document.getElementById('host').attachShadow({mode: 'open'});
              root.innerHTML = '<p id="inner">Inside shadow</p><input id="shadow-input" type="text">';
            </script>
            </body></html>
            """);
}
