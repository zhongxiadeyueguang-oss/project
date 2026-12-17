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
	var btn4=document.getElementById('btn4');
	var dis4=document.getElementById('dis4');
	btn4.onmouseover=function(){
	    dis4.style.display="block";
	}
	btn4.onmouseout=function(){
	    dis4.style.display='none';
	}
}
document.addEventListener('DOMContentLoaded', function() {
    const controlBtns = document.querySelectorAll('.control-btn');
    const contentItems = document.querySelectorAll('.content-item');
    controlBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            controlBtns.forEach(item => item.classList.remove('active'));
            this.classList.add('active');
            const currentIndex = this.getAttribute('data-index');
            contentItems.forEach(item => item.classList.remove('active'));
            const targetContent = document.querySelector(`.content-item[data-index="${currentIndex}"]`);
            targetContent.classList.add('active');
        });
    });
});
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
document.addEventListener('DOMContentLoaded', function() {
    const dropdownBtn3 = document.getElementById('dropdownBtn3');
    const dropdownList3 = document.getElementById('dropdownList3');
    const dropdownItems3 = document.querySelectorAll('.dropdown-item3');
    dropdownBtn3.addEventListener('click', function() {
        dropdownList3.classList.toggle('show');
    });
    dropdownItems3.forEach(item => {
        item.addEventListener('click', function() {
            const selectedText3 = this.getAttribute('data-value');
            dropdownBtn3.textContent = selectedText3;
            dropdownList3.classList.remove('show');
        });
    });
    document.addEventListener('click', function(e) {
        if (!e.target.closest('.dropdown')) {
            dropdownList3.classList.remove('show');
        }
    });
});
document.addEventListener('DOMContentLoaded', function() {
    const dropdownBtn4 = document.getElementById('dropdownBtn4');
    const dropdownList4 = document.getElementById('dropdownList4');
    const dropdownItems4 = document.querySelectorAll('.dropdown-item4');
    dropdownBtn4.addEventListener('click', function() {
        dropdownList4.classList.toggle('show');
    });
    dropdownItems4.forEach(item => {
        item.addEventListener('click', function() {
            const selectedText4 = this.getAttribute('data-value');
            dropdownBtn4.textContent = selectedText4;
            dropdownList4.classList.remove('show');
        });
    });
    document.addEventListener('click', function(e) {
        if (!e.target.closest('.dropdown')) {
            dropdownList4.classList.remove('show');
        }
    });
});
document.addEventListener('DOMContentLoaded', function() {
    const dropdownBtn5 = document.getElementById('dropdownBtn5');
    const dropdownList5 = document.getElementById('dropdownList5');
    const dropdownItems5 = document.querySelectorAll('.dropdown-item5');
    dropdownBtn5.addEventListener('click', function() {
        dropdownList5.classList.toggle('show');
    });
    dropdownItems5.forEach(item => {
        item.addEventListener('click', function() {
            const selectedText5 = this.getAttribute('data-value');
            dropdownBtn5.textContent = selectedText5;
            dropdownList5.classList.remove('show');
        });
    });
    document.addEventListener('click', function(e) {
        if (!e.target.closest('.dropdown')) {
            dropdownList5.classList.remove('show');
        }
    });
});
document.addEventListener('DOMContentLoaded', function() {
     const playerData = [
        {jerseyNum: 0, name: "德瑞恩/西伯恩", age: 26, birthday: "2000-05-26", height: 201, weight: 82, position: "控球后卫/得分后卫"},
        {jerseyNum: 1, name: "孟子凯", age: 29, birthday: "1996-11-18", height: 205, weight: 100, position: "大前锋/小前锋"},
        {jerseyNum: 2, name: "廖三宁", age: 25, birthday: "2001-01-29", height: 192, weight: 80, position: "控球后卫/得分后卫"},
        {jerseyNum: 3, name: "范汇鎏", age: 27, birthday: "1998-08-03", height: 191, weight: 88, position: "得分后卫/控球后卫"},
		{jerseyNum: 4, name: "葛志鹏", age: 20, birthday: "2006-01-01", height: 190, weight: 85, position: "后卫"},
		{jerseyNum: 6, name: "张帆", age: 30, birthday: "1995-01-02", height: 193, weight: 85, position: "得分后卫/控球后卫"},
        {jerseyNum: 7, name: "丁柏瑜", age: 20, birthday: "2005-04-16", height: 190, weight: 80, position: "控球后卫/得分后卫"},
        {jerseyNum: 8, name: "宋柏玮", age: 29, birthday: "1996-11-09", height: 206, weight: 101, position: "大前锋/小前锋"},
        {jerseyNum: 10, name: "邹雨宸", age: 29, birthday: "1996-07-05", height: 207, weight: 125, position: "中锋"},
        {jerseyNum: 11, name: "金鑫", age: 31, birthday: "1995-01-10", height: 197, weight: 106, position: "大前锋/小前锋"},
        {jerseyNum: 12, name: "沈梓捷", age: 28, birthday: "1997-09-03", height: 210, weight: 114, position: "中锋/大前锋"},
        {jerseyNum: 13, name: "雷吉纳德·库里", age: 26, birthday: "2000-03-21", height: 208, weight: 113, position: "中锋"},
        {jerseyNum: 15, name: "杜伯超", age: 26, birthday: "1999-07-28", height: 208, weight: 108, position: "中锋"},
        {jerseyNum: 16, name: "费奕晨", age: 21, birthday: "2004-09-28", height: 191, weight: 72, position: "得分后卫/控球后卫"},
        {jerseyNum: 17, name: "方佳晨", age: 27, birthday: "1999-01-06", height: 181, weight: 81, position: "控球后卫"},
        {jerseyNum: 18, name: "宋文浩", age: 21, birthday: "2005-02-16", height: 201, weight: 86, position: "控球后卫/得分后卫"},
        {jerseyNum: 19, name: "张益灵", age: 21, birthday: "2005-03-14", height: 206, weight: 97, position: "小前锋/大前锋"},
        {jerseyNum: 20, name: "江林俊", age: 21, birthday: "2005-04-23", height: 199, weight: 90, position: "小前锋/得分后卫"},
        {jerseyNum: 24, name: "格兰特·里勒", age: 29, birthday: "1997-02-08", height: 188, weight: 86, position: "得分后卫"},
        {jerseyNum: 77, name: "李秉聪", age: 20, birthday: "2005-12-07", height: 192, weight: 88, position: "得分后卫/小前锋"}
    ];
	const sortState = {
		jerseyNum: true,
		name: true,
		age: true,
		birthday: true,
		height: true,
		weight: true,
		position: true
	};
	let currentKey = '';
	const sortBtns = document.querySelectorAll('.sort-btn');
	const dataBody = document.getElementById('dataBody');
	renderTable(playerData);
	sortBtns.forEach(btn => {
		btn.addEventListener('click', function() {
			const key = this.dataset.key;
			if (currentKey === key) {
				sortState[key] = !sortState[key];
			} else {
				sortState[key] = true;
				currentKey = key;
				sortBtns.forEach(b => b.classList.remove('active'));
				this.classList.add('active');
			}
			const sortedData = sortData(playerData, key, sortState[key]);
			renderTable(sortedData);
		});
	});

	function sortData(data, key, isAsc) {
		const copyData = [...data];
		copyData.sort((a, b) => {
			let valueA = a[key];
			let valueB = b[key];
			switch (key) {
				case 'jerseyNum':
				case 'age':
				case 'height':
				case 'weight':
					return isAsc ? (valueA - valueB) : (valueB - valueA);
				case 'birthday':
					const dateA = new Date(valueA);
					const dateB = new Date(valueB);
					return isAsc ? (dateA - dateB) : (dateB - dateA);
				case 'name':
				case 'position':
					return isAsc 
						? valueA.localeCompare(valueB, 'zh-CN') 
						: valueB.localeCompare(valueA, 'zh-CN');
				default:
					return 0;
			}
		});
		return copyData;
	}
	function renderTable(data) {
		if (!dataBody) return;
		dataBody.innerHTML = '';
		data.forEach(player => {
			const tr = document.createElement('tr');
			tr.innerHTML = `
				<td>${player.jerseyNum}</td>
				<td>${player.name}</td>
				<td>${player.age}</td>
				<td>${player.birthday}</td>
				<td>${player.height}</td>
				<td>${player.weight}</td>
				<td>${player.position}</td>
			`;
			dataBody.appendChild(tr);
		});
	}
});