class Phone:
    IMEI = None
    producer = None
    __current_voltage = None

    def call_4g(self):
        print("4g通话已开启")

class Phone2022(Phone):
    face = "10001"

    def call_5g(self):
        print("5g通话已开启")

    def save(self):
        super().call_4g()
        print("让CPU以单核模式运行以节省电量")
phone = Phone2022()
phone.save()
