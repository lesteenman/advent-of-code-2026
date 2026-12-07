# input_file = "demo-input.txt"
input_file = "real-input.txt"

counts: dict[int, int] = {}

with open(input_file, "r", encoding="utf-8") as file:
    for line in file:
        num = int(line.rstrip())
        counts[num] = counts.get(num, 0) + 1

ordered_nums = sorted(counts.items(), key=lambda x: x[1], reverse=True)
top_three = list(map(lambda x: x[0], ordered_nums[:3]))

print(top_three[0] * top_three[1] * top_three[2])