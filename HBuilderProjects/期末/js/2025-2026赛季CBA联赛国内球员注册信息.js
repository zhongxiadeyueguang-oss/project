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
