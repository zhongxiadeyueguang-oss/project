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
    initList();
}
const config = {
    total: 40,
    initShow: 20,
    loadStep: 20
};
let currentShow = config.initShow;
const dataList = [
    { text: "2025-2026赛季CBA联赛国内球员注册信息", time: "2025-08-06", link: "./2025-2026赛季CBA联赛国内球员注册信息.html" },
    { text: "2025-2026赛季CBA联赛外籍球员注册信息（截至12月29日10点）", time: "2025-12-29", link: "#" },
    { text: "2025-2026赛季外籍球员优先续约权交易信息（12月12日）", time: "2025-12-12", link: "#" },
    { text: "CBA联赛自由球员名单（11月22日）", time: "2025-11-22", link: "#" },
    { text: "CBA公司关于公布2025年CBA选秀大会选秀结果的函", time: "2025-07-26", link: "#" },
    { text: "CBA公司关于公布2025年CBA选秀权交易结果及选秀大会最终选秀顺位的函", time: "2025-07-25", link: "#" },
    { text: "2025年CBA选秀球员名单", time: "2025-07-24", link: "#" },
    { text: "CBA公司关于取消陈威翰2025年CBA选秀资格的函", time: "2025-07-24", link: "#" },
    { text: "CBA公司关于2025-2026赛季CBA俱乐部对外籍球员行使优先续约权名单公示的函", time: "2025-07-21", link: "#" },
    { text: "CBA公司关于举办2025年中国人寿CBA选秀训练营相关事宜的函", time: "2025-07-08", link: "#" },
    { text: "CBA公司关于公示2025年CBA选秀球员名单的函", time: "2025-07-02", link: "#" },
    { text: "2025-2026赛季CBA联赛球员选秀、工资帽、聘用及交易管理规定", time: "2025-07-01", link: "#" },
    { text: "CBA公司关于2025年CBA选秀报名有关事宜的函", time: "2025-05-30", link: "#" },
    { text: "CBA公司关于公布2025年CBA选秀大会初始选秀顺位的函", time: "2025-05-22", link: "#" },
    { text: "2024-2025赛季CBA联赛外籍球员注册信息（3月31日上午10点注册截止）", time: "2025-03-29", link: "#" },
    { text: "CBA公司发布《中国男子篮球职业联赛国内球员基础信息白皮书（2024-2025赛季）》", time: "2025-02-11", link: "#" },
    { text: "2024-2025赛季外籍球员优先续约权交易信息（11月29日）", time: "2024-11-29", link: "#" },
    { text: "2024-2025赛季CBA联赛国内球员注册信息", time: "2024-08-06", link: "#" },
    { text: "CBA公司关于公布2024年CBA选秀大会选秀结果的函", time: "2024-07-27", link: "#" },
    { text: "CBA公司关于公布2024年CBA选秀权交易结果及选秀大会最终选秀顺位的函", time: "2024-07-26", link: "#" },
    
	{ text: "CBA公司关于CBA俱乐部对2023-2024赛季注册外籍球员行使优先续约权名单公示的函The Letter of CBA League Company on the Public Announce", time: "2024-07-22", link: "#" },
    { text: "CBA公司关于取消于浩洋2024年CBA选秀资格的函", time: "2024-07-19", link: "#" },
    { text: "2024年CBA选秀球员名单", time: "2024-07-19", link: "#" },
    { text: "2024-2025赛季CBA联赛球员选秀、工资帽、聘用及交易管理规定", time: "2024-07-06", link: "#" },
    { text: "CBA公司关于公示2024年CBA选秀球员名单的函", time: "2024-07-03", link: "#" },
    { text: "CBA公司关于2024年CBA选秀报名有关事宜的函", time: "2024-05-31", link: "#" },
    { text: "CBA公司关于公布2024年CBA选秀大会初始选秀顺位的函", time: "2024-05-27", link: "#" },
    { text: "CBA公司关于2023-2024赛季CBA联赛国内球员交易窗口期有关事宜的通知", time: "2024-01-03", link: "#" },
    { text: "2023-2024赛季CBA联赛外籍球员优先续约权交易信息", time: "2023-12-25", link: "#" },
	{ text: "2023-2024赛季CBA联赛国内球员注册信息", time: "2023-08-10", link: "#" },
	{ text: "CBA公司关于CBA俱乐部对2022-2023赛季注册外籍球员行使优先续约权名单公示的函", time: "2023-07-25", link: "#" },
	{ text: "2023-2024赛季CBA联赛球员选秀、工资帽、聘用及交易管理规定", time: "2023-07-25", link: "#" },
	{ text: "CBA公司关于公布2023年CBA选秀大会选秀结果的函", time: "2023-07-17", link: "#" },
	{ text: "CBA公司关于公布2023年CBA选秀权交易结果及选秀大会最终选秀顺位的函", time: "2023-07-14", link: "#" },
	{ text: "2023年CBA选秀球员名单", time: "2023-07-10", link: "#" },
	{ text: "CBA公司关于公示2023年CBA 选秀球员名单的函", time: "2023-07-05", link: "#" },
	{ text: "CBA公司关于公布2023年CBA选秀大会初始选秀顺位的函", time: "2023-06-07", link: "#" },
	{ text: "2022-2023赛季CBA联赛外籍球员优先续约权交易信息", time: "2023-04-05", link: "#" },
	{ text: "2022-2023赛季CBA联赛外籍球员注册信息（截至4月5日）", time: "2023-04-05", link: "#" },
	{ text: "2022-2023赛季CBA联赛国内球员注册信息", time: "2023-03-16", link: "#" }
];

// 生成列表项（渲染DOM）- 整行超链接
function createItems() {
    console.log("开始生成列表项");
    const listBox = document.getElementById('listBox');
    if (!listBox) {
        console.error("获取不到listBox元素！");
        return;
    }
    listBox.innerHTML = "";
    dataList.forEach((item, idx) => {
        const li = document.createElement('li');
        li.className = 'list-item';
        // 整行包裹超链接
        li.innerHTML = `
            <a href="${item.link}" target="_blank" class="item-link">
                <span class="text">${item.text}</span>
                <span class="time">${item.time}</span>
            </a>
        `;
        listBox.appendChild(li);
        console.log(`生成第${idx+1}条：${item.text}，链接：${item.link}`);
    });
}

function showItems(count) {
    const items = document.querySelectorAll('.list-item');
    console.log(`当前要显示${count}条，总共有${items.length}条`);
    const showNum = Math.min(count, config.total);
    items.forEach((item, idx) => {
        item.style.display = idx < showNum ? 'block' : 'none';
    });
    if (showNum >= config.total) {
        const loadBtn = document.getElementById('loadBtn');
        if (loadBtn) loadBtn.style.display = 'none';
    }
}

function initList() {
    createItems();
    showItems(currentShow);
    const loadBtn = document.getElementById('loadBtn');
    if (loadBtn) {
        loadBtn.addEventListener('click', () => {
            currentShow += config.loadStep;
            showItems(currentShow);
        });
    } else {
        console.error("获取不到loadBtn元素！");
    }
}