"use strict";
document.addEventListener('DOMContentLoaded', () => {
  const context = document.body.dataset.context || '';
  const search = document.querySelector('#hdSearch');
  const suggestions = document.querySelector('#hdSuggestions');
  let timer, serial = 0;
  const money = value => new Intl.NumberFormat('vi-VN', {maximumFractionDigits:0}).format(value) + '₫';
  if (search && suggestions) {
    search.addEventListener('input', () => {
      clearTimeout(timer);const ticket = ++serial;
      const q = search.value.trim();suggestions.replaceChildren();suggestions.hidden=true;
      if(q.length < 2) return;
      timer=setTimeout(async () => {
        try {
          const response=await fetch(context+'/search/suggest?q='+encodeURIComponent(q),{headers:{Accept:'application/json'}});
          if(!response.ok) return;const data=await response.json();if(ticket!==serial) return;
          for(const p of data){
            const link=document.createElement('a');link.className='hd-suggestion-item';link.href=context+p.link;
            const img=document.createElement('img');img.src=context+'/'+p.image;img.alt='';img.onerror=()=>{img.onerror=null;img.src=context+'/assets/images/placeholder.svg';};
            const info=document.createElement('span');const name=document.createElement('strong');name.textContent=p.name;const price=document.createElement('span');price.className='hd-price d-block';price.textContent=money(p.price);
            info.append(name,price);if(p.oldPrice){const old=document.createElement('small');old.className='hd-old-price';old.textContent=money(p.oldPrice);info.append(old);}
            link.append(img,info);suggestions.append(link);
          }suggestions.hidden=data.length===0;
        }catch(e){suggestions.hidden=true;}
      },300);
    });
    search.addEventListener('keydown', e=>{if(e.key==='Escape')suggestions.hidden=true;});
    document.addEventListener('click',e=>{if(!e.target.closest('.hd-search'))suggestions.hidden=true;});
  }
  const picker=document.querySelector('#variantPicker'),quantity=document.querySelector('#hdQuantity');
  if(picker && quantity){const update=()=>{const opt=picker.selectedOptions[0];const stock=Number(opt?.dataset.stock||0);quantity.max=String(Math.min(99,stock||99));if(Number(quantity.value)>Number(quantity.max))quantity.value=quantity.max;};picker.addEventListener('change',update);update();}
});

// Hiện/ẩn mật khẩu khi người dùng bấm biểu tượng mắt.
document.addEventListener('click', function (event) {
  const button = event.target.closest('[data-hd-toggle-password]');
  if (!button) return;
  const input = document.getElementById(button.dataset.hdTogglePassword);
  if (input) input.type = input.type === 'password' ? 'text' : 'password';
});
