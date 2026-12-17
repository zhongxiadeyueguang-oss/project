var carouselData = [
    {
        img: "img/ligue1_itl_176285152936514.webp",
        text: "第二届中国人寿·CBA俱乐部杯小组赛赛区及分组信息公布！",
        link: "#"
    },
    {
        img: "img/ligue1_itl_176240111791341.webp",
        text: "2025-2026赛季CBA联赛外籍球员注册信息（截至12月27日10点）",
        link: "#"
    },
    {
        img: "img/ligue1_itl_176240111791341.webp",
        text: "2025-2026赛季CBA联赛国内球员注册信息",
        link: "./2025-2026赛季CBA联赛国内球员注册信息.html"
    }
];
var timer, index = 0;
var carouselList, indicators;
const itemWidth = 940;
const dataLen = carouselData.length;
const listLen = dataLen + 1;
window.onload = function(){
    initCarousel();
    bindIndicatorClick();
    startCarousel();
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
function initCarousel() {
    carouselList = document.querySelector('.carousel-list');
    indicators = document.querySelectorAll('.indicator-item');
}
function startCarousel() {
    timer = setInterval(showNext, 15000);
}
function stopCarousel() {
    clearInterval(timer);
}
function updateCarousel() {
    carouselList.style.transform = `translateX(-${index * itemWidth}px)`;
    const activeIdx = index % dataLen;
    indicators.forEach((item, idx) => {
        item.classList.toggle('active', idx === activeIdx);
    });
}
function showNext() {	
    stopCarousel();
    index++;
    updateCarousel();
    if (index === listLen - 1) {
        setTimeout(() => {
            carouselList.style.transition = 'none';
            index = 0;
            updateCarousel();
            setTimeout(() => {
                carouselList.style.transition = 'transform 0.5s ease';
            }, 50);
        }, 500);
    }
    startCarousel();
}
function showPrev() {
  stopCarousel();
  if (index === 0) { // 无缝回滚
    carouselList.style.transition = 'none';
    index = listLen - 1;
    updateCarousel();
    setTimeout(() => {
      carouselList.style.transition = 'transform 0.5s ease';
      index--;
      updateCarousel();
      startCarousel();
    }, 50);
  } else {
    index--;
    updateCarousel();
    startCarousel();
  }
}
function bindIndicatorClick() {
    indicators.forEach(item => {
        item.addEventListener('click', function() {
            stopCarousel();
            index = parseInt(this.dataset.index);
            updateCarousel();
            startCarousel();
        });
    });
    const focus = document.getElementById('focus');
    focus.addEventListener('mouseenter', stopCarousel);
    focus.addEventListener('mouseleave', startCarousel);
}