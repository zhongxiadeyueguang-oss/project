import random
num = random.randint(1, 10)
for i in range(3):
    j = random.randint(1, 10)
    if (num < j):
        print(f"猜大了,随机数是{num},猜的数是{j}")
    elif(num > j):
        print(f"猜小了,随机数是{num},猜的数是{j}")
    elif(num == j):
        print(f"猜对了,随机数是{num},猜的数是{j}")
