// Lokale Nachbildung der Canvas-Laufzeit, nur zum Ansehen: helmet, {{…}}, sc-if.
class DCLogic{constructor(p){this.props=p||{};this.state={}}setState(s){Object.assign(this.state,s)}renderVals(){return{}}}
window.DCLogic=DCLogic;
document.addEventListener('DOMContentLoaded',()=>{
 const sc=document.querySelector('script[data-dc-script]');let vals={};
 try{const C=new Function('DCLogic',sc.textContent+';return Component;')(DCLogic);const d=JSON.parse(sc.dataset.props||'{}');const p={};for(const k in d){if(d[k]&&d[k].default!==undefined)p[k]=d[k].default}vals=new C(p).renderVals()||{}}catch(e){document.title='DCERR '+e}
 const get=x=>{x=x.trim();if(x==='true')return true;if(x==='false')return false;if(/^-?\d+(\.\d+)?$/.test(x))return +x;return x.split('.').reduce((o,k)=>o==null?undefined:o[k],vals)};
 const h=document.querySelector('helmet');if(h){[...h.childNodes].forEach(n=>document.head.appendChild(n));h.remove()}
 let el;while((el=document.querySelector('sc-if'))){const m=/{{(.*?)}}/.exec(el.getAttribute('value')||'');const v=m?get(m[1]):false;if(v){el.replaceWith(...el.childNodes)}else el.remove()}
 const sub=s=>s.replace(/{{(.*?)}}/g,(_,x)=>{const v=get(x);return typeof v==='function'||v==null?'':String(v)});
 const w=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT);let n;while((n=w.nextNode()))if(n.nodeValue.includes('{{'))n.nodeValue=sub(n.nodeValue);
 document.querySelectorAll('*').forEach(e=>{for(const a of [...e.attributes]){if(a.value.includes('{{')){const m=/^{{(.*?)}}$/.exec(a.value.trim());if(m&&typeof get(m[1])==='function')e.removeAttribute(a.name);else e.setAttribute(a.name,sub(a.value))}}});
 const x=document.querySelector('x-dc');if(x)x.style.display='contents';
 document.documentElement.setAttribute('data-ready','1');
});
