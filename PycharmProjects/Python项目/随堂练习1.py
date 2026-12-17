a = input("请输入一个字符串:")
for i in a:
    if a.count(i) > 1:
        a = a.replace(i, "", a.count(i)-1)
print(a)
