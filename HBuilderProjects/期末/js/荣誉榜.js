window.onload = function(){
    var btn1=document.getElementById('btn1');
    var dis1=document.getElementById('dis1');
    btn1.onmouseover=function(){
        dis1.style.display="block";
    }
    btn1.onmouseout=function(){
        dis1.style.display='none';
    }
	var btn2=document.getElementById('btn2');
	var dis2=document.getElementById('dis2');
	btn2.onmouseover=function(){
	    dis2.style.display="block";
	}
	btn2.onmouseout=function(){
	    dis2.style.display='none';
	}
	var btn3=document.getElementById('btn3');
	var dis3=document.getElementById('dis3');
	btn3.onmouseover=function(){
	    dis3.style.display="block";
	}
	btn3.onmouseout=function(){
	    dis3.style.display='none';
	}
}
document.addEventListener('DOMContentLoaded', function() {
    const dropdownBtn = document.getElementById('dropdownBtn');
    const dropdownList = document.getElementById('dropdownList');
    const dropdownItems = document.querySelectorAll('.dropdown-item');
    dropdownBtn.addEventListener('click', function() {
        dropdownList.classList.toggle('show');
    });
    dropdownItems.forEach(item => {
        item.addEventListener('click', function() {
            const selectedText = this.getAttribute('data-value');
            dropdownBtn.textContent = selectedText;
            dropdownList.classList.remove('show');
        });
    });
    document.addEventListener('click', function(e) {
        if (!e.target.closest('.dropdown')) {
            dropdownList.classList.remove('show');
        }
    });
});
document.addEventListener('DOMContentLoaded', function() {
    const dropdownBtn2 = document.getElementById('dropdownBtn2');
    const dropdownList2 = document.getElementById('dropdownList2');
    const dropdownItems2 = document.querySelectorAll('.dropdown-item2');
    dropdownBtn2.addEventListener('click', function() {
        dropdownList2.classList.toggle('show');
    });
    dropdownItems2.forEach(item => {
        item.addEventListener('click', function() {
            const selectedText2 = this.getAttribute('data-value');
            dropdownBtn2.textContent = selectedText2;
            dropdownList2.classList.remove('show');
        });
    });
    document.addEventListener('click', function(e) {
        if (!e.target.closest('.dropdown')) {
            dropdownList2.classList.remove('show');
        }
    });
});
function downloadImage(imgSrc) {
    if (!imgSrc) {
        const imgElement = document.querySelector('.hover-image');
        imgSrc = imgElement ? imgElement.src : '';
    }
    if (!imgSrc) {
        alert('未找到图片地址！');
        return;
    }
	const imgName = '海报-' + imgSrc.split('/').pop(); // 用原文件名作为下载名
	const link = document.createElement('a');
    link.href = imgSrc;
    link.download = imgName;
    link.click();
}