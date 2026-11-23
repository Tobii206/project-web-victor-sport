(function () {
    'use strict';
    var money=new Intl.NumberFormat('vi-VN');
    function escText(value){return String(value||'').trim();}
    function savings(option,select){
        if(!option || !option.value)return '';
        if(option.dataset.savings)return 'Giảm '+option.dataset.savings;
        if(option.dataset.value)return 'Giảm '+money.format(Number(option.dataset.value))+(option.dataset.percent==='true'?'%':' đ');
        if(option.dataset.freeship==='true'){
            if(select.dataset.choPhi==='true')return 'Tính sau khi có phí giao hàng';
            var fee=Number(option.dataset.giamPhi||0);
            return fee>0?'Giảm phí tối đa '+money.format(fee)+' đ':'Ưu đãi phí giao hàng';
        }
        var amount=Number(option.dataset.giam||0);
        return amount>0?'Giảm '+money.format(amount)+' đ':'Ưu đãi cho đơn hàng';
    }
    function make(tag,cls,text){
        var node=document.createElement(tag);if(cls)node.className=cls;if(text)node.textContent=text;return node;
    }
    function init(select){
        if(select.dataset.voucherReady==='true')return;
        select.dataset.voucherReady='true';
        var box=make('div','voucher-picker');
        var trigger=make('button','voucher-picker-trigger');trigger.type='button';trigger.setAttribute('aria-haspopup','listbox');trigger.setAttribute('aria-expanded','false');
        var panel=make('div','voucher-picker-panel');panel.hidden=true;
        var head=make('div','voucher-picker-head');
        var title=make('strong','voucher-picker-title','Chọn phiếu phù hợp');
        var close=make('button','voucher-picker-close','×');close.type='button';close.setAttribute('aria-label','Đóng danh sách phiếu');
        head.append(title,close);
        var intro=make('p','voucher-picker-intro','Chọn ưu đãi để xem mức giảm được áp dụng cho đơn hàng.');
        var list=make('div','voucher-picker-list');list.setAttribute('role','listbox');
        panel.append(head,intro,list);
        box.append(trigger,panel);
        select.insertAdjacentElement('afterend',box);
        select.classList.add('voucher-native-select');select.tabIndex=-1;select.setAttribute('aria-hidden','true');
        function closePanel(){panel.hidden=true;trigger.setAttribute('aria-expanded','false');}
        function toggle(){
            var opening=panel.hidden;panel.hidden=!opening;trigger.setAttribute('aria-expanded',String(opening));
            if(opening){var selected=list.querySelector('[aria-selected="true"]');if(selected)selected.focus();}
        }
        function makeChoice(option,groupName){
            if(option.disabled)return null;
            var choice=make('button','voucher-choice');choice.type='button';choice.setAttribute('role','option');
            choice.setAttribute('aria-selected',String(option.value===select.value));
            var top=make('span','voucher-choice-top');
            var code=option.dataset.code||(!option.value?'ƯU ĐÃI':escText(option.textContent).split(/[—-]/)[0]);
            top.append(make('span','voucher-code',code));
            if(option.value)top.append(make('span','voucher-saving',savings(option,select)));
            var name=option.dataset.title||(!option.value?escText(option.textContent):escText(option.textContent).replace(code,'').replace(/^[\s—-]+/,'').replace(/\s+\(.*$/,''));
            var detail=make('span','voucher-choice-name',name||'Ưu đãi tự động');
            choice.append(top,detail);
            var minimum=Number(option.dataset.minimum||0);
            if(minimum>0)choice.append(make('span','voucher-condition','Đơn tối thiểu '+money.format(minimum)+' đ'));
            else if(option.dataset.freeship==='true'&&select.dataset.choPhi==='true')choice.append(make('span','voucher-condition','Mức giảm phí giao hàng cập nhật sau khi có báo giá'));
            else if(groupName)choice.append(make('span','voucher-condition',groupName));
            choice.addEventListener('click',function(){
                select.value=option.value;
                update();
                select.dispatchEvent(new Event('input',{bubbles:true}));
                select.dispatchEvent(new Event('change',{bubbles:true}));
                closePanel();trigger.focus();
            });
            return choice;
        }
        function update(){
            var option=select.options[select.selectedIndex]||select.options[0];
            var coPhieu=Array.from(select.options).some(function(item){return !!item.value&&!item.disabled;});
            var trangThaiTrong=select.disabled||!coPhieu;
            trigger.replaceChildren();
            var icon=make('span','voucher-trigger-icon','%');
            var textWrap=make('span','voucher-trigger-copy');
            var name=trangThaiTrong?'Chưa có phiếu phù hợp':(option?(option.dataset.title||escText(option.textContent).replace(/^[^—]+[—-]\s*/, '').replace(/\s+\(.*$/,'')):'Chọn phiếu giảm giá');
            var code=trangThaiTrong?'ƯU ĐÃI ĐƠN HÀNG':(option&&option.value?(option.dataset.code||escText(option.textContent).split(/[—-]/)[0].trim()):'TÙY CHỌN');
            textWrap.append(make('span','voucher-trigger-code',code||'ƯU ĐÃI'),make('strong','voucher-trigger-name',name||'Ưu đãi tốt nhất'));
            trigger.append(icon,textWrap);
            if(trangThaiTrong){trigger.append(make('span','voucher-empty-status',select.disabled?'Thêm sản phẩm để xem ưu đãi':'Chưa có phiếu áp dụng'));}
            else if(option&&option.value)trigger.append(make('span','voucher-trigger-saving',savings(option,select)));
            if(!trangThaiTrong)trigger.append(make('span','voucher-trigger-chevron','⌄'));
            list.replaceChildren();
            Array.from(select.children).forEach(function(child){
                if(child.tagName==='OPTGROUP'){
                    var choices=Array.from(child.children).map(function(opt){return makeChoice(opt,child.label);}).filter(Boolean);
                    if(!choices.length)return;
                    list.append(make('p','voucher-group-label',child.label));
                    choices.forEach(function(choice){list.append(choice);});
                }else{
                    var choice=makeChoice(child,'');if(choice)list.append(choice);
                }
            });
            if(select.disabled||!coPhieu){trigger.disabled=true;box.classList.add('is-disabled');}
            else{trigger.disabled=false;box.classList.remove('is-disabled');}
            box.classList.toggle('is-empty',trangThaiTrong);
            box.classList.toggle('has-selection',!!(option&&option.value));
        }
        trigger.addEventListener('click',toggle);close.addEventListener('click',closePanel);
        document.addEventListener('pointerdown',function(event){if(!box.contains(event.target))closePanel();});
        document.addEventListener('keydown',function(event){if(event.key==='Escape'&&!panel.hidden){closePanel();trigger.focus();}});
        select.addEventListener('change',update);
        var oldHandler=select.onchange;
        if(oldHandler&&!oldHandler.__voucherWrapped){
            var wrapped=function(event){var result=oldHandler.call(this,event);update();return result;};
            wrapped.__voucherWrapped=true;select.onchange=wrapped;
        }
        new MutationObserver(update).observe(select,{childList:true,subtree:true,attributes:true,attributeFilter:['disabled','selected','hidden']});
        update();
    }
    function start(){document.querySelectorAll('#phieuGiamGiaOnline,#discountCouponId').forEach(init);}
    if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',start,{once:true});else start();
})();
