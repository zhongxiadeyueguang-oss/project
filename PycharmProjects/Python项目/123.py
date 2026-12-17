import math
class value:
    def max(self, a, b, c):
        self.a = a
        self.b = b
        self.c = c
        return (-b+math.sqrt(b**2-4*a*c))/(2*a), (-b-math.sqrt(b**2-4*a*c))/(2*a)

    def sam(self, a, b):
        self.a = a
        self.b = b
        return -(b/(2*a))

    def mix(self):
        return "该方程无实数根"


v = value()
a = float(input("请输入a:"))
b = float(input("请输入b:"))
c = float(input("请输入c:"))
if b ** 2 - 4 * a * c > 0:
    print(v.max(a, b, c))
elif b ** 2 - 4 * a * c == 0:
    print(v.sam(a, b))
elif b ** 2 - 4 * a * c < 0:
    print(v.mix())
