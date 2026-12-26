const groups = [
 ['Development',['JAVA','ANDROID']], ['IT Support',['IT_SUPPORT']],
 ['PLC Programming',['PLC_PROGRAMMING']], ['Embedded Systems',['EMBEDDED_SYSTEMS']]
];
const statuses = ['NOT_APPLIES','PENDING','SHORT_LISTED','APPLIED','INTERVIEW','OFFER','ACCEPTED','REJECTED','WITHDRAWN'];
const labels = {NOT_APPLIES:'Not applies',PENDING:'Pending',SHORT_LISTED:'Short listed',LINKED_IN:'Linked-IN',INDEED:'Indeed',STEPSTONE:'Stepstone',SELF_PORTAL:'Self-Portal',LINKEDIN_EASY_APPLY:'linkked-in Easy apply',GLASS_DOOR:'Glass Door',EMAIL:'Email',OTHER:'Other'};
const label = v => labels[v] || v?.replaceAll('_',' ') || '';
const $ = id => document.getElementById(id);
let data = [], group = 0, sortKey = 'applicationDate', direction = -1;
const columns = [['applicationDate','Date'],['jobTitle','Job title'],['companyName','Company'],['jobType','Position'],['location','Location'],['jobPostingUrl','Posting link'],['contactPerson','Contact person'],['jobId','Job ID'],['applicationMethod','Method'],['status','Status'],['statusUpdatedOn','Status Updated On'],['notes','Notes']];
function feedback(message, error=false){$('feedback').textContent=message;$('feedback').className=error?'error':'notice';}
async function request(url, options={}){
 const response=await fetch(url,options);
 if(response.redirected || !response.ok) throw Error(response.status===404?'Application not found.':'Request failed. Please sign in again if your session expired.');
 return response.json();
}
async function refresh(){
 try{data=await request('/api/applications');render();feedback('Applications refreshed.');}
 catch(e){feedback(e.message,true);}
}
function render(){
 $('tabs').replaceChildren();
 groups.forEach(([name],i)=>{const b=document.createElement('button');b.textContent=name;b.className=i===group?'active':'';b.setAttribute('aria-pressed',String(i===group));b.onclick=()=>{group=i;$('all').checked=false;render();};$('tabs').append(b);});
 const query=$('search').value.toLowerCase(), status=$('status').value;
 const filtered=data.filter(x=>($('all').checked || groups[group][1].includes(x.jobType)) && (x.companyName||'').toLowerCase().includes(query) && (!status || x.status===status));
 filtered.sort((a,b)=>direction*String(a[sortKey]??'').localeCompare(String(b[sortKey]??''),undefined,{numeric:true,sensitivity:'base'}));
 $('head').replaceChildren();
 columns.forEach(([key,title])=>{const th=document.createElement('th');const b=document.createElement('button');b.className='secondary';b.textContent=title+(sortKey===key?(direction===1?' ↑':' ↓'):'');b.onclick=()=>{direction=sortKey===key?-direction:1;sortKey=key;render();};th.append(b);$('head').append(th);});
 
 const actionsHeader=document.createElement('th');actionsHeader.setAttribute('aria-label','Row actions');$('head').append(actionsHeader);
 $('rows').replaceChildren();
 filtered.forEach(x=>{
 const tr=document.createElement('tr');
 columns.forEach(([key])=>{
 const td=document.createElement('td');
 if(key==='status'){
 const select=document.createElement('select');select.setAttribute('aria-label','Status for '+x.jobTitle);
 statuses.forEach(s=>select.add(new Option(label(s),s,false,s===x.status)));
 select.onchange=async()=>{const next=select.value;select.disabled=true;
 try{const saved=await request('/api/applications/'+x.id+'/status',{method:'PATCH',headers:{'Content-Type':'application/json',[document.querySelector('meta[name="_csrf_header"]').content]:document.querySelector('meta[name="_csrf"]').content},body:JSON.stringify({status:next})});data=data.map(v=>v.id===saved.id?saved:v);render();feedback('Status saved.');}
 catch(e){select.value=x.status;select.disabled=false;feedback(e.message,true);}};
 td.append(select);
 }else if(key==='jobPostingUrl' && /^https?:\/\//i.test(x[key]||'')){
 const a=document.createElement('a');a.href=x[key];a.textContent='Open';a.target='_blank';a.rel='noopener noreferrer';td.append(a);
 }else{td.textContent=['jobType','applicationMethod'].includes(key)?label(x[key]):(x[key]??'');if(key==='statusUpdatedOn' && x[key]) td.textContent=new Date(x[key]).toLocaleString();if(key==='notes')td.className='notes';}
 tr.append(td);
 });
 const td=document.createElement('td');td.className='row-actions';
 const edit=document.createElement('a');edit.href='/applications/'+x.id+'/edit';edit.textContent='✎';edit.title='Edit';edit.setAttribute('aria-label','Edit '+x.jobTitle);
 const del=document.createElement('button');del.type='button';del.textContent='🗑';del.title='Delete';del.setAttribute('aria-label','Delete '+x.jobTitle);
 del.onclick=async()=>{
  if(!confirm('Delete the application for '+x.companyName+'? This cannot be undone.')) return;
  del.disabled=true;
  try{
   const response=await fetch('/api/applications/'+x.id,{method:'DELETE',headers:{[document.querySelector('meta[name="_csrf_header"]').content]:document.querySelector('meta[name="_csrf"]').content}});
   if(response.redirected || !response.ok) throw Error('Could not delete application.');
   data=data.filter(v=>v.id!==x.id);render();feedback('Application deleted.');
  }catch(e){del.disabled=false;feedback(e.message,true);}
 };
 td.append(edit,del);tr.append(td);$('rows').append(tr);
 });
 $('count').textContent=filtered.length+' application(s)';
}
statuses.forEach(s=>$('status').add(new Option(label(s),s)));
$('search').oninput=render;$('status').onchange=render;$('all').onchange=render;$('refresh').onclick=refresh;
refresh();
