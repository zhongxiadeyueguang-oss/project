import pygame
import random
import sys

all_block = [
    [[0, 0], [0, 1], [0, 2], [0, 3], ],
    [[0, 0], [0, 1], [1, 0], [1, 1], ],
    [[0, 0], [1, 0], [0, 1], [0, 2], ],
    [[0, 0], [1, 0], [0, -1], [0, -2], ],
    [[0, 0], [0, 1], [1, 1], [1, 2], ],
    [[0, 0], [0, -1], [1, -1], [1, -2], ],
    [[0, 0], [0, 1], [0, -1], [1, 0], ],
]
background = [[0 for column in range(0, 10)]for row in range(0, 22)]
background[0] = [1 for column in range(0, 10)]
times = 0
score = [0]
gameover = []
press = False
select_block = list(random.choice(all_block))
initial_position = [21, 5]
pygame.init()
screen = pygame.display.set_mode((400, 800))
def block_down():
    y, x = initial_position
    y -= 1
    for row, column in select_block:
        row += y
        column += x
        if background[row][column]:
            break
    else:
        initial_position.clear()
        initial_position.extend([y, x])
        return
    y, x = initial_position
    for row, column in select_block:
        row += y
        column += x
        background[row][column] = 1
    complete_row = []
    for row in range(1, 21):
        if 0 not in background[row]:
            complete_row.append(row)
    for row in complete_row:
        background.pop(row)
        background.append(list(0 for column in range(0, 10)))
    score[0] += len(complete_row)
    pygame.display.set_caption('Tetris, Your Score: ' + str(score[0]) + ' By Tonymot')
    select_block.clear()
    select_block.extend(list(random.choice(all_block)))
    initial_position.clear()
    initial_position.extend([20, 5])
    y, x = initial_position
    for row, column in select_block:
        row += y
        column += x
        if background[row][column] == 1:
            gameover.append(1)
def draw_block():
    y, x = initial_position
    for row, column in select_block:
        row += y
        column += x
        pygame.draw.rect(screen, (255, 165, 0), (column*40, 800-row*40, 38, 38))
    for row in range(1, 21):
        for column in range(0, 10):
            if background[row][column] == 1:
                pygame.draw.rect(screen, (0, 0, 255), (column*40, 800-row*40, 38, 38))
def rotate():
    y, x = initial_position
    rotating_position = [(-column, row)for row, column in select_block]
    for row, column in rotating_position:
        row += y
        column += x
        if column < 0 or column > 9 or background[row][column]:
            break
    else:
        select_block.clear()
        select_block.extend(rotating_position)
def move(d):
    y, x = initial_position
    x += d
    for row, column in select_block:
        row += y
        column += x
        if column < 0 or column > 9 or background[row][column]:
            break
    else:
        initial_position.clear()
        initial_position.extend([y, x])
while True:
    screen.fill((255, 255, 255))
    for event in pygame.event.get():
        if event.type == pygame.QUIT:
            sys.exit()
        if event.type == pygame.KEYDOWN:
            if event.key == pygame.K_DOWN:
                press = True
            if event.key == pygame.K_UP:
                rotate()
            if event.key == pygame.K_LEFT:
                move(-1)
            if event.key == pygame.K_RIGHT:
                move(1)
        if event.type == pygame.KEYUP:
            if event.key == pygame.K_DOWN:
                press = False
    times += 1
    if times >= 50:
        block_down()
        times = 0
    if press:
        times += 10
    if gameover:
        sys.exit()
    draw_block()
    pygame.time.Clock().tick(200)
    pygame.display.flip()
