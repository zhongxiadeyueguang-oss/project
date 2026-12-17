f = open("C:\\Users\\27173\\Desktop\\bill.txt", "r", encoding="UTF-8")
f1 = open("C:\\Users\\27173\\Desktop\\新.txt", "w", encoding="UTF-8")
alist = f.readlines()
for i in alist:
    a = i.split(",")
    if a[4] == "测试\n":
        continue
    else:
        f1.write(i)
f1 = open("C:\\Users\\27173\\Desktop\\新.txt", "r", encoding="UTF-8")
print(f1.read())
f1.close()
