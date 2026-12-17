import __name__
import time

# 登录微信
__name__.auto_login(hotReload=True)  # hotReload=True 可以保留登录状态，避免重复扫码


def send_first_emoticon(to_user):
    """
    向指定用户发送第一个表情包
    :param to_user: 接收消息的用户昵称或备注
    """
    try:
        # 获取用户列表
        friends = __name__.get_friends(update=True)

        # 查找目标用户
        target_user = None
        for friend in friends:
            if friend['NickName'] == to_user or friend['RemarkName'] == to_user:
                target_user = friend
                break

        if not target_user:
            print(f"未找到用户: {to_user}")
            return

        # 获取表情包列表（前20个）
        emoticons = __name__.get_emoticon_list()
        if not emoticons:
            print("未获取到表情包")
            return

        # 发送第一个表情包
        first_emoticon = emoticons[0]
        __name__.send_emoticon(first_emoticon['Md5'], toUserName=target_user['UserName'])
        print(f"已向 {to_user} 发送第一个表情包")

    except Exception as e:
        print(f"发送失败: {str(e)}")


if __name__ == "__main__":
    # 替换为你要发送的目标用户昵称或备注
    target_username = "文件传输助手"  # 默认为文件传输助手，可修改为其他好友

    # 发送第一个表情包
    send_first_emoticon(target_username)

    # 等待一段时间后退出
    time.sleep(5)
    __name__.logout()
