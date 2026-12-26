(() => {
 let theme;
 try {theme=localStorage.getItem('tracker-theme');} catch {}
 if(!theme) theme=matchMedia('(prefers-color-scheme: dark)').matches?'dark':'light';
 document.documentElement.dataset.theme=theme;
 document.addEventListener('DOMContentLoaded',()=>{
  const button=document.querySelector('.theme-toggle');
  if(!button) return;
  const update=()=>button.setAttribute('aria-pressed',String(document.documentElement.dataset.theme==='dark'));
  update();
  button.onclick=()=>{
   const next=document.documentElement.dataset.theme==='dark'?'light':'dark';
   document.documentElement.dataset.theme=next;
   try{localStorage.setItem('tracker-theme',next);}catch{}
   update();
  };
 });
})();
