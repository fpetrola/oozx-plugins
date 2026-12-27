/*
 * Copyright (c) 2023-2026 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.fpetrola.oozx.speccy.devices.spec256;

import com.fpetrola.z80.cpu.State;

import static com.fpetrola.oozx.speccy.devices.spec256.Lanes.*;

/** Written by PlanesGenerator from the model's opcode tables. Do not edit: PlanesGeneratorTest writes it again. */
class GeneratedPlanesCore extends PlanesCore {
  GeneratedPlanesCore(State machine, Planes planes, Alignment alignment) {
    super(machine, planes, alignment);
  }

  void run(int pc) {
    table(pc, peek(pc));
  }

  private void tableCB(int pc, int opcode) {
    switch (opcode) {
      case 0x00 -> instruction187(pc);
      case 0x01 -> instruction188(pc);
      case 0x02 -> instruction189(pc);
      case 0x03 -> instruction190(pc);
      case 0x04 -> instruction191(pc);
      case 0x05 -> instruction192(pc);
      case 0x06 -> instruction193(pc);
      case 0x07 -> instruction6(pc);
      case 0x08 -> instruction194(pc);
      case 0x09 -> instruction195(pc);
      case 0x0A -> instruction196(pc);
      case 0x0B -> instruction197(pc);
      case 0x0C -> instruction198(pc);
      case 0x0D -> instruction199(pc);
      case 0x0E -> instruction200(pc);
      case 0x0F -> instruction14(pc);
      case 0x10 -> instruction201(pc);
      case 0x11 -> instruction202(pc);
      case 0x12 -> instruction203(pc);
      case 0x13 -> instruction204(pc);
      case 0x14 -> instruction205(pc);
      case 0x15 -> instruction206(pc);
      case 0x16 -> instruction207(pc);
      case 0x17 -> instruction22(pc);
      case 0x18 -> instruction208(pc);
      case 0x19 -> instruction209(pc);
      case 0x1A -> instruction210(pc);
      case 0x1B -> instruction211(pc);
      case 0x1C -> instruction212(pc);
      case 0x1D -> instruction213(pc);
      case 0x1E -> instruction214(pc);
      case 0x1F -> instruction29(pc);
      case 0x20 -> instruction215(pc);
      case 0x21 -> instruction216(pc);
      case 0x22 -> instruction217(pc);
      case 0x23 -> instruction218(pc);
      case 0x24 -> instruction219(pc);
      case 0x25 -> instruction220(pc);
      case 0x26 -> instruction221(pc);
      case 0x27 -> instruction222(pc);
      case 0x28 -> instruction223(pc);
      case 0x29 -> instruction224(pc);
      case 0x2A -> instruction225(pc);
      case 0x2B -> instruction226(pc);
      case 0x2C -> instruction227(pc);
      case 0x2D -> instruction228(pc);
      case 0x2E -> instruction229(pc);
      case 0x2F -> instruction230(pc);
      case 0x30 -> instruction231(pc);
      case 0x31 -> instruction232(pc);
      case 0x32 -> instruction233(pc);
      case 0x33 -> instruction234(pc);
      case 0x34 -> instruction235(pc);
      case 0x35 -> instruction236(pc);
      case 0x36 -> instruction237(pc);
      case 0x37 -> instruction238(pc);
      case 0x38 -> instruction239(pc);
      case 0x39 -> instruction240(pc);
      case 0x3A -> instruction241(pc);
      case 0x3B -> instruction242(pc);
      case 0x3C -> instruction243(pc);
      case 0x3D -> instruction244(pc);
      case 0x3E -> instruction245(pc);
      case 0x3F -> instruction246(pc);
      case 0x40, 0x41, 0x42, 0x43, 0x44, 0x45, 0x46, 0x47, 0x48, 0x49, 0x4A, 0x4B, 0x4C, 0x4D, 0x4E, 0x4F, 0x50, 0x51, 0x52, 0x53, 0x54, 0x55, 0x56, 0x57, 0x58, 0x59, 0x5A, 0x5B, 0x5C, 0x5D, 0x5E, 0x5F, 0x60, 0x61, 0x62, 0x63, 0x64, 0x65, 0x66, 0x67, 0x68, 0x69, 0x6A, 0x6B, 0x6C, 0x6D, 0x6E, 0x6F, 0x70, 0x71, 0x72, 0x73, 0x74, 0x75, 0x76, 0x77, 0x78, 0x79, 0x7A, 0x7B, 0x7C, 0x7D, 0x7E, 0x7F -> {}
      case 0x80 -> instruction247(pc);
      case 0x81 -> instruction248(pc);
      case 0x82 -> instruction249(pc);
      case 0x83 -> instruction250(pc);
      case 0x84 -> instruction251(pc);
      case 0x85 -> instruction252(pc);
      case 0x86 -> instruction253(pc);
      case 0x87 -> instruction254(pc);
      case 0x88 -> instruction255(pc);
      case 0x89 -> instruction256(pc);
      case 0x8A -> instruction257(pc);
      case 0x8B -> instruction258(pc);
      case 0x8C -> instruction259(pc);
      case 0x8D -> instruction260(pc);
      case 0x8E -> instruction261(pc);
      case 0x8F -> instruction262(pc);
      case 0x90 -> instruction263(pc);
      case 0x91 -> instruction264(pc);
      case 0x92 -> instruction265(pc);
      case 0x93 -> instruction266(pc);
      case 0x94 -> instruction267(pc);
      case 0x95 -> instruction268(pc);
      case 0x96 -> instruction269(pc);
      case 0x97 -> instruction270(pc);
      case 0x98 -> instruction271(pc);
      case 0x99 -> instruction272(pc);
      case 0x9A -> instruction273(pc);
      case 0x9B -> instruction274(pc);
      case 0x9C -> instruction275(pc);
      case 0x9D -> instruction276(pc);
      case 0x9E -> instruction277(pc);
      case 0x9F -> instruction278(pc);
      case 0xA0 -> instruction279(pc);
      case 0xA1 -> instruction280(pc);
      case 0xA2 -> instruction281(pc);
      case 0xA3 -> instruction282(pc);
      case 0xA4 -> instruction283(pc);
      case 0xA5 -> instruction284(pc);
      case 0xA6 -> instruction285(pc);
      case 0xA7 -> instruction286(pc);
      case 0xA8 -> instruction287(pc);
      case 0xA9 -> instruction288(pc);
      case 0xAA -> instruction289(pc);
      case 0xAB -> instruction290(pc);
      case 0xAC -> instruction291(pc);
      case 0xAD -> instruction292(pc);
      case 0xAE -> instruction293(pc);
      case 0xAF -> instruction294(pc);
      case 0xB0 -> instruction295(pc);
      case 0xB1 -> instruction296(pc);
      case 0xB2 -> instruction297(pc);
      case 0xB3 -> instruction298(pc);
      case 0xB4 -> instruction299(pc);
      case 0xB5 -> instruction300(pc);
      case 0xB6 -> instruction301(pc);
      case 0xB7 -> instruction302(pc);
      case 0xB8 -> instruction303(pc);
      case 0xB9 -> instruction304(pc);
      case 0xBA -> instruction305(pc);
      case 0xBB -> instruction306(pc);
      case 0xBC -> instruction307(pc);
      case 0xBD -> instruction308(pc);
      case 0xBE -> instruction309(pc);
      case 0xBF -> instruction310(pc);
      case 0xC0 -> instruction311(pc);
      case 0xC1 -> instruction312(pc);
      case 0xC2 -> instruction313(pc);
      case 0xC3 -> instruction314(pc);
      case 0xC4 -> instruction315(pc);
      case 0xC5 -> instruction316(pc);
      case 0xC6 -> instruction317(pc);
      case 0xC7 -> instruction318(pc);
      case 0xC8 -> instruction319(pc);
      case 0xC9 -> instruction320(pc);
      case 0xCA -> instruction321(pc);
      case 0xCB -> instruction322(pc);
      case 0xCC -> instruction323(pc);
      case 0xCD -> instruction324(pc);
      case 0xCE -> instruction325(pc);
      case 0xCF -> instruction326(pc);
      case 0xD0 -> instruction327(pc);
      case 0xD1 -> instruction328(pc);
      case 0xD2 -> instruction329(pc);
      case 0xD3 -> instruction330(pc);
      case 0xD4 -> instruction331(pc);
      case 0xD5 -> instruction332(pc);
      case 0xD6 -> instruction333(pc);
      case 0xD7 -> instruction334(pc);
      case 0xD8 -> instruction335(pc);
      case 0xD9 -> instruction336(pc);
      case 0xDA -> instruction337(pc);
      case 0xDB -> instruction338(pc);
      case 0xDC -> instruction339(pc);
      case 0xDD -> instruction340(pc);
      case 0xDE -> instruction341(pc);
      case 0xDF -> instruction342(pc);
      case 0xE0 -> instruction343(pc);
      case 0xE1 -> instruction344(pc);
      case 0xE2 -> instruction345(pc);
      case 0xE3 -> instruction346(pc);
      case 0xE4 -> instruction347(pc);
      case 0xE5 -> instruction348(pc);
      case 0xE6 -> instruction349(pc);
      case 0xE7 -> instruction350(pc);
      case 0xE8 -> instruction351(pc);
      case 0xE9 -> instruction352(pc);
      case 0xEA -> instruction353(pc);
      case 0xEB -> instruction354(pc);
      case 0xEC -> instruction355(pc);
      case 0xED -> instruction356(pc);
      case 0xEE -> instruction357(pc);
      case 0xEF -> instruction358(pc);
      case 0xF0 -> instruction359(pc);
      case 0xF1 -> instruction360(pc);
      case 0xF2 -> instruction361(pc);
      case 0xF3 -> instruction362(pc);
      case 0xF4 -> instruction363(pc);
      case 0xF5 -> instruction364(pc);
      case 0xF6 -> instruction365(pc);
      case 0xF7 -> instruction366(pc);
      case 0xF8 -> instruction367(pc);
      case 0xF9 -> instruction368(pc);
      case 0xFA -> instruction369(pc);
      case 0xFB -> instruction370(pc);
      case 0xFC -> instruction371(pc);
      case 0xFD -> instruction372(pc);
      case 0xFE -> instruction373(pc);
      case 0xFF -> instruction374(pc);
    }
  }

  private void tableDDCB(int pc, int opcode) {
    switch (opcode) {
      case 0x00 -> instruction476(pc);
      case 0x01 -> instruction477(pc);
      case 0x02 -> instruction478(pc);
      case 0x03 -> instruction479(pc);
      case 0x04 -> instruction480(pc);
      case 0x05 -> instruction481(pc);
      case 0x06 -> instruction482(pc);
      case 0x07 -> instruction483(pc);
      case 0x08 -> instruction484(pc);
      case 0x09 -> instruction485(pc);
      case 0x0A -> instruction486(pc);
      case 0x0B -> instruction487(pc);
      case 0x0C -> instruction488(pc);
      case 0x0D -> instruction489(pc);
      case 0x0E -> instruction490(pc);
      case 0x0F -> instruction491(pc);
      case 0x10 -> instruction492(pc);
      case 0x11 -> instruction493(pc);
      case 0x12 -> instruction494(pc);
      case 0x13 -> instruction495(pc);
      case 0x14 -> instruction496(pc);
      case 0x15 -> instruction497(pc);
      case 0x16 -> instruction498(pc);
      case 0x17 -> instruction499(pc);
      case 0x18 -> instruction500(pc);
      case 0x19 -> instruction501(pc);
      case 0x1A -> instruction502(pc);
      case 0x1B -> instruction503(pc);
      case 0x1C -> instruction504(pc);
      case 0x1D -> instruction505(pc);
      case 0x1E -> instruction506(pc);
      case 0x1F -> instruction507(pc);
      case 0x20 -> instruction508(pc);
      case 0x21 -> instruction509(pc);
      case 0x22 -> instruction510(pc);
      case 0x23 -> instruction511(pc);
      case 0x24 -> instruction512(pc);
      case 0x25 -> instruction513(pc);
      case 0x26 -> instruction514(pc);
      case 0x27 -> instruction515(pc);
      case 0x28 -> instruction516(pc);
      case 0x29 -> instruction517(pc);
      case 0x2A -> instruction518(pc);
      case 0x2B -> instruction519(pc);
      case 0x2C -> instruction520(pc);
      case 0x2D -> instruction521(pc);
      case 0x2E -> instruction522(pc);
      case 0x2F -> instruction523(pc);
      case 0x30 -> instruction524(pc);
      case 0x31 -> instruction525(pc);
      case 0x32 -> instruction526(pc);
      case 0x33 -> instruction527(pc);
      case 0x34 -> instruction528(pc);
      case 0x35 -> instruction529(pc);
      case 0x36 -> instruction530(pc);
      case 0x37 -> instruction531(pc);
      case 0x38 -> instruction532(pc);
      case 0x39 -> instruction533(pc);
      case 0x3A -> instruction534(pc);
      case 0x3B -> instruction535(pc);
      case 0x3C -> instruction536(pc);
      case 0x3D -> instruction537(pc);
      case 0x3E -> instruction538(pc);
      case 0x3F -> instruction539(pc);
      case 0x40, 0x41, 0x42, 0x43, 0x44, 0x45, 0x46, 0x47, 0x48, 0x49, 0x4A, 0x4B, 0x4C, 0x4D, 0x4E, 0x4F, 0x50, 0x51, 0x52, 0x53, 0x54, 0x55, 0x56, 0x57, 0x58, 0x59, 0x5A, 0x5B, 0x5C, 0x5D, 0x5E, 0x5F, 0x60, 0x61, 0x62, 0x63, 0x64, 0x65, 0x66, 0x67, 0x68, 0x69, 0x6A, 0x6B, 0x6C, 0x6D, 0x6E, 0x6F, 0x70, 0x71, 0x72, 0x73, 0x74, 0x75, 0x76, 0x77, 0x78, 0x79, 0x7A, 0x7B, 0x7C, 0x7D, 0x7E, 0x7F -> {}
      case 0x80 -> instruction540(pc);
      case 0x81 -> instruction541(pc);
      case 0x82 -> instruction542(pc);
      case 0x83 -> instruction543(pc);
      case 0x84 -> instruction544(pc);
      case 0x85 -> instruction545(pc);
      case 0x86 -> instruction546(pc);
      case 0x87 -> instruction547(pc);
      case 0x88 -> instruction548(pc);
      case 0x89 -> instruction549(pc);
      case 0x8A -> instruction550(pc);
      case 0x8B -> instruction551(pc);
      case 0x8C -> instruction552(pc);
      case 0x8D -> instruction553(pc);
      case 0x8E -> instruction554(pc);
      case 0x8F -> instruction555(pc);
      case 0x90 -> instruction556(pc);
      case 0x91 -> instruction557(pc);
      case 0x92 -> instruction558(pc);
      case 0x93 -> instruction559(pc);
      case 0x94 -> instruction560(pc);
      case 0x95 -> instruction561(pc);
      case 0x96 -> instruction562(pc);
      case 0x97 -> instruction563(pc);
      case 0x98 -> instruction564(pc);
      case 0x99 -> instruction565(pc);
      case 0x9A -> instruction566(pc);
      case 0x9B -> instruction567(pc);
      case 0x9C -> instruction568(pc);
      case 0x9D -> instruction569(pc);
      case 0x9E -> instruction570(pc);
      case 0x9F -> instruction571(pc);
      case 0xA0 -> instruction572(pc);
      case 0xA1 -> instruction573(pc);
      case 0xA2 -> instruction574(pc);
      case 0xA3 -> instruction575(pc);
      case 0xA4 -> instruction576(pc);
      case 0xA5 -> instruction577(pc);
      case 0xA6 -> instruction578(pc);
      case 0xA7 -> instruction579(pc);
      case 0xA8 -> instruction580(pc);
      case 0xA9 -> instruction581(pc);
      case 0xAA -> instruction582(pc);
      case 0xAB -> instruction583(pc);
      case 0xAC -> instruction584(pc);
      case 0xAD -> instruction585(pc);
      case 0xAE -> instruction586(pc);
      case 0xAF -> instruction587(pc);
      case 0xB0 -> instruction588(pc);
      case 0xB1 -> instruction589(pc);
      case 0xB2 -> instruction590(pc);
      case 0xB3 -> instruction591(pc);
      case 0xB4 -> instruction592(pc);
      case 0xB5 -> instruction593(pc);
      case 0xB6 -> instruction594(pc);
      case 0xB7 -> instruction595(pc);
      case 0xB8 -> instruction596(pc);
      case 0xB9 -> instruction597(pc);
      case 0xBA -> instruction598(pc);
      case 0xBB -> instruction599(pc);
      case 0xBC -> instruction600(pc);
      case 0xBD -> instruction601(pc);
      case 0xBE -> instruction602(pc);
      case 0xBF -> instruction603(pc);
      case 0xC0 -> instruction604(pc);
      case 0xC1 -> instruction605(pc);
      case 0xC2 -> instruction606(pc);
      case 0xC3 -> instruction607(pc);
      case 0xC4 -> instruction608(pc);
      case 0xC5 -> instruction609(pc);
      case 0xC6 -> instruction610(pc);
      case 0xC7 -> instruction611(pc);
      case 0xC8 -> instruction612(pc);
      case 0xC9 -> instruction613(pc);
      case 0xCA -> instruction614(pc);
      case 0xCB -> instruction615(pc);
      case 0xCC -> instruction616(pc);
      case 0xCD -> instruction617(pc);
      case 0xCE -> instruction618(pc);
      case 0xCF -> instruction619(pc);
      case 0xD0 -> instruction620(pc);
      case 0xD1 -> instruction621(pc);
      case 0xD2 -> instruction622(pc);
      case 0xD3 -> instruction623(pc);
      case 0xD4 -> instruction624(pc);
      case 0xD5 -> instruction625(pc);
      case 0xD6 -> instruction626(pc);
      case 0xD7 -> instruction627(pc);
      case 0xD8 -> instruction628(pc);
      case 0xD9 -> instruction629(pc);
      case 0xDA -> instruction630(pc);
      case 0xDB -> instruction631(pc);
      case 0xDC -> instruction632(pc);
      case 0xDD -> instruction633(pc);
      case 0xDE -> instruction634(pc);
      case 0xDF -> instruction635(pc);
      case 0xE0 -> instruction636(pc);
      case 0xE1 -> instruction637(pc);
      case 0xE2 -> instruction638(pc);
      case 0xE3 -> instruction639(pc);
      case 0xE4 -> instruction640(pc);
      case 0xE5 -> instruction641(pc);
      case 0xE6 -> instruction642(pc);
      case 0xE7 -> instruction643(pc);
      case 0xE8 -> instruction644(pc);
      case 0xE9 -> instruction645(pc);
      case 0xEA -> instruction646(pc);
      case 0xEB -> instruction647(pc);
      case 0xEC -> instruction648(pc);
      case 0xED -> instruction649(pc);
      case 0xEE -> instruction650(pc);
      case 0xEF -> instruction651(pc);
      case 0xF0 -> instruction652(pc);
      case 0xF1 -> instruction653(pc);
      case 0xF2 -> instruction654(pc);
      case 0xF3 -> instruction655(pc);
      case 0xF4 -> instruction656(pc);
      case 0xF5 -> instruction657(pc);
      case 0xF6 -> instruction658(pc);
      case 0xF7 -> instruction659(pc);
      case 0xF8 -> instruction660(pc);
      case 0xF9 -> instruction661(pc);
      case 0xFA -> instruction662(pc);
      case 0xFB -> instruction663(pc);
      case 0xFC -> instruction664(pc);
      case 0xFD -> instruction665(pc);
      case 0xFE -> instruction666(pc);
      case 0xFF -> instruction667(pc);
    }
  }

  private void tableDD(int pc, int opcode) {
    switch (opcode) {
      case 0x00, 0x18, 0x20, 0x28, 0x30, 0x31, 0x33, 0x38, 0x3B, 0x76, 0xC0, 0xC2, 0xC3, 0xC8, 0xC9, 0xCA, 0xD0, 0xD2, 0xD3, 0xD8, 0xDA, 0xDD, 0xE0, 0xE2, 0xE8, 0xE9, 0xEA, 0xED, 0xF0, 0xF2, 0xF3, 0xF8, 0xF9, 0xFA, 0xFB, 0xFD -> {}
      case 0x01 -> instruction385(pc);
      case 0x02 -> instruction1(pc);
      case 0x03 -> instruction2(pc);
      case 0x04 -> instruction3(pc);
      case 0x05 -> instruction4(pc);
      case 0x06 -> instruction386(pc);
      case 0x07 -> instruction6(pc);
      case 0x08 -> instruction7(pc);
      case 0x09 -> instruction387(pc);
      case 0x0A -> instruction9(pc);
      case 0x0B -> instruction10(pc);
      case 0x0C -> instruction11(pc);
      case 0x0D -> instruction12(pc);
      case 0x0E -> instruction388(pc);
      case 0x0F -> instruction14(pc);
      case 0x10 -> instruction15(pc);
      case 0x11 -> instruction389(pc);
      case 0x12 -> instruction17(pc);
      case 0x13 -> instruction18(pc);
      case 0x14 -> instruction19(pc);
      case 0x15 -> instruction20(pc);
      case 0x16 -> instruction390(pc);
      case 0x17 -> instruction22(pc);
      case 0x19 -> instruction391(pc);
      case 0x1A -> instruction24(pc);
      case 0x1B -> instruction25(pc);
      case 0x1C -> instruction26(pc);
      case 0x1D -> instruction27(pc);
      case 0x1E -> instruction392(pc);
      case 0x1F -> instruction29(pc);
      case 0x21 -> instruction393(pc);
      case 0x22 -> instruction394(pc);
      case 0x23 -> instruction395(pc);
      case 0x24 -> instruction396(pc);
      case 0x25 -> instruction397(pc);
      case 0x26 -> instruction398(pc);
      case 0x27 -> instruction36(pc);
      case 0x29 -> instruction399(pc);
      case 0x2A -> instruction400(pc);
      case 0x2B -> instruction401(pc);
      case 0x2C -> instruction402(pc);
      case 0x2D -> instruction403(pc);
      case 0x2E -> instruction404(pc);
      case 0x2F -> instruction43(pc);
      case 0x32 -> instruction405(pc);
      case 0x34 -> instruction406(pc);
      case 0x35 -> instruction407(pc);
      case 0x36 -> instruction408(pc);
      case 0x37 -> instruction48(pc);
      case 0x39 -> instruction409(pc);
      case 0x3A -> instruction410(pc);
      case 0x3C -> instruction51(pc);
      case 0x3D -> instruction52(pc);
      case 0x3E -> instruction411(pc);
      case 0x3F -> instruction54(pc);
      case 0x40 -> instruction55(pc);
      case 0x41 -> instruction56(pc);
      case 0x42 -> instruction57(pc);
      case 0x43 -> instruction58(pc);
      case 0x44 -> instruction412(pc);
      case 0x45 -> instruction413(pc);
      case 0x46 -> instruction414(pc);
      case 0x47 -> instruction62(pc);
      case 0x48 -> instruction63(pc);
      case 0x49 -> instruction64(pc);
      case 0x4A -> instruction65(pc);
      case 0x4B -> instruction66(pc);
      case 0x4C -> instruction415(pc);
      case 0x4D -> instruction416(pc);
      case 0x4E -> instruction417(pc);
      case 0x4F -> instruction70(pc);
      case 0x50 -> instruction71(pc);
      case 0x51 -> instruction72(pc);
      case 0x52 -> instruction73(pc);
      case 0x53 -> instruction74(pc);
      case 0x54 -> instruction418(pc);
      case 0x55 -> instruction419(pc);
      case 0x56 -> instruction420(pc);
      case 0x57 -> instruction78(pc);
      case 0x58 -> instruction79(pc);
      case 0x59 -> instruction80(pc);
      case 0x5A -> instruction81(pc);
      case 0x5B -> instruction82(pc);
      case 0x5C -> instruction421(pc);
      case 0x5D -> instruction422(pc);
      case 0x5E -> instruction423(pc);
      case 0x5F -> instruction86(pc);
      case 0x60 -> instruction424(pc);
      case 0x61 -> instruction425(pc);
      case 0x62 -> instruction426(pc);
      case 0x63 -> instruction427(pc);
      case 0x64 -> instruction428(pc);
      case 0x65 -> instruction429(pc);
      case 0x66 -> instruction430(pc);
      case 0x67 -> instruction431(pc);
      case 0x68 -> instruction432(pc);
      case 0x69 -> instruction433(pc);
      case 0x6A -> instruction434(pc);
      case 0x6B -> instruction435(pc);
      case 0x6C -> instruction436(pc);
      case 0x6D -> instruction437(pc);
      case 0x6E -> instruction438(pc);
      case 0x6F -> instruction439(pc);
      case 0x70 -> instruction440(pc);
      case 0x71 -> instruction441(pc);
      case 0x72 -> instruction442(pc);
      case 0x73 -> instruction443(pc);
      case 0x74 -> instruction444(pc);
      case 0x75 -> instruction445(pc);
      case 0x77 -> instruction446(pc);
      case 0x78 -> instruction110(pc);
      case 0x79 -> instruction111(pc);
      case 0x7A -> instruction112(pc);
      case 0x7B -> instruction113(pc);
      case 0x7C -> instruction447(pc);
      case 0x7D -> instruction448(pc);
      case 0x7E -> instruction449(pc);
      case 0x7F -> instruction117(pc);
      case 0x80 -> instruction118(pc);
      case 0x81 -> instruction119(pc);
      case 0x82 -> instruction120(pc);
      case 0x83 -> instruction121(pc);
      case 0x84 -> instruction450(pc);
      case 0x85 -> instruction451(pc);
      case 0x86 -> instruction452(pc);
      case 0x87 -> instruction125(pc);
      case 0x88 -> instruction126(pc);
      case 0x89 -> instruction127(pc);
      case 0x8A -> instruction128(pc);
      case 0x8B -> instruction129(pc);
      case 0x8C -> instruction453(pc);
      case 0x8D -> instruction454(pc);
      case 0x8E -> instruction455(pc);
      case 0x8F -> instruction133(pc);
      case 0x90 -> instruction134(pc);
      case 0x91 -> instruction135(pc);
      case 0x92 -> instruction136(pc);
      case 0x93 -> instruction137(pc);
      case 0x94 -> instruction456(pc);
      case 0x95 -> instruction457(pc);
      case 0x96 -> instruction458(pc);
      case 0x97 -> instruction141(pc);
      case 0x98 -> instruction142(pc);
      case 0x99 -> instruction143(pc);
      case 0x9A -> instruction144(pc);
      case 0x9B -> instruction145(pc);
      case 0x9C -> instruction459(pc);
      case 0x9D -> instruction460(pc);
      case 0x9E -> instruction461(pc);
      case 0x9F -> instruction149(pc);
      case 0xA0 -> instruction150(pc);
      case 0xA1 -> instruction151(pc);
      case 0xA2 -> instruction152(pc);
      case 0xA3 -> instruction153(pc);
      case 0xA4 -> instruction462(pc);
      case 0xA5 -> instruction463(pc);
      case 0xA6 -> instruction464(pc);
      case 0xA7 -> instruction157(pc);
      case 0xA8 -> instruction158(pc);
      case 0xA9 -> instruction159(pc);
      case 0xAA -> instruction160(pc);
      case 0xAB -> instruction161(pc);
      case 0xAC -> instruction465(pc);
      case 0xAD -> instruction466(pc);
      case 0xAE -> instruction467(pc);
      case 0xAF -> instruction165(pc);
      case 0xB0 -> instruction166(pc);
      case 0xB1 -> instruction167(pc);
      case 0xB2 -> instruction168(pc);
      case 0xB3 -> instruction169(pc);
      case 0xB4 -> instruction468(pc);
      case 0xB5 -> instruction469(pc);
      case 0xB6 -> instruction470(pc);
      case 0xB7 -> instruction173(pc);
      case 0xB8 -> instruction174(pc);
      case 0xB9 -> instruction175(pc);
      case 0xBA -> instruction176(pc);
      case 0xBB -> instruction177(pc);
      case 0xBC -> instruction471(pc);
      case 0xBD -> instruction472(pc);
      case 0xBE -> instruction473(pc);
      case 0xBF -> instruction181(pc);
      case 0xC1 -> instruction182(pc);
      case 0xC4 -> instruction474(pc);
      case 0xC5 -> instruction184(pc);
      case 0xC6 -> instruction475(pc);
      case 0xC7, 0xCF, 0xD7, 0xDF, 0xE7, 0xEF, 0xF7, 0xFF -> instruction186(pc);
      case 0xCB -> tableDDCB(pc, peek(pc + 3));
      case 0xCC -> instruction668(pc);
      case 0xCD -> instruction669(pc);
      case 0xCE -> instruction670(pc);
      case 0xD1 -> instruction378(pc);
      case 0xD4 -> instruction671(pc);
      case 0xD5 -> instruction380(pc);
      case 0xD6 -> instruction672(pc);
      case 0xD9 -> instruction382(pc);
      case 0xDB -> instruction383(pc);
      case 0xDC -> instruction673(pc);
      case 0xDE -> instruction674(pc);
      case 0xE1 -> instruction675(pc);
      case 0xE3 -> instruction676(pc);
      case 0xE4 -> instruction677(pc);
      case 0xE5 -> instruction678(pc);
      case 0xE6 -> instruction679(pc);
      case 0xEB -> instruction680(pc);
      case 0xEC -> instruction681(pc);
      case 0xEE -> instruction682(pc);
      case 0xF1 -> instruction683(pc);
      case 0xF4 -> instruction684(pc);
      case 0xF5 -> instruction685(pc);
      case 0xF6 -> instruction686(pc);
      case 0xFC -> instruction687(pc);
      case 0xFE -> instruction688(pc);
    }
  }

  private void tableED(int pc, int opcode) {
    switch (opcode) {
      case 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F, 0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16, 0x17, 0x18, 0x19, 0x1A, 0x1B, 0x1C, 0x1D, 0x1E, 0x1F, 0x20, 0x21, 0x22, 0x23, 0x24, 0x25, 0x26, 0x27, 0x28, 0x29, 0x2A, 0x2B, 0x2C, 0x2D, 0x2E, 0x2F, 0x30, 0x31, 0x32, 0x33, 0x34, 0x35, 0x36, 0x37, 0x38, 0x39, 0x3A, 0x3B, 0x3C, 0x3D, 0x3E, 0x3F, 0x41, 0x45, 0x46, 0x47, 0x49, 0x4D, 0x4E, 0x4F, 0x51, 0x55, 0x56, 0x59, 0x5D, 0x5E, 0x61, 0x65, 0x66, 0x69, 0x6D, 0x6E, 0x70, 0x71, 0x75, 0x76, 0x77, 0x79, 0x7B, 0x7D, 0x7E, 0x7F, 0x80, 0x81, 0x82, 0x83, 0x84, 0x85, 0x86, 0x87, 0x88, 0x89, 0x8A, 0x8B, 0x8C, 0x8D, 0x8E, 0x8F, 0x90, 0x91, 0x92, 0x93, 0x94, 0x95, 0x96, 0x97, 0x98, 0x99, 0x9A, 0x9B, 0x9C, 0x9D, 0x9E, 0x9F, 0xA4, 0xA5, 0xA6, 0xA7, 0xAC, 0xAD, 0xAE, 0xAF, 0xB4, 0xB5, 0xB6, 0xB7, 0xBC, 0xBD, 0xBE, 0xBF, 0xC0, 0xC1, 0xC2, 0xC3, 0xC4, 0xC5, 0xC6, 0xC7, 0xC8, 0xC9, 0xCA, 0xCB, 0xCC, 0xCD, 0xCE, 0xCF, 0xD0, 0xD1, 0xD2, 0xD3, 0xD4, 0xD5, 0xD6, 0xD7, 0xD8, 0xD9, 0xDA, 0xDB, 0xDC, 0xDD, 0xDE, 0xDF, 0xE0, 0xE1, 0xE2, 0xE3, 0xE4, 0xE5, 0xE6, 0xE7, 0xE8, 0xE9, 0xEA, 0xEB, 0xEC, 0xED, 0xEE, 0xEF, 0xF0, 0xF1, 0xF2, 0xF3, 0xF4, 0xF5, 0xF6, 0xF7, 0xF8, 0xF9, 0xFA, 0xFB, 0xFC, 0xFD, 0xFE, 0xFF -> {}
      case 0x40 -> instruction696(pc);
      case 0x42 -> instruction697(pc);
      case 0x43 -> instruction698(pc);
      case 0x44, 0x4C, 0x54, 0x5C, 0x64, 0x6C, 0x74, 0x7C -> instruction699(pc);
      case 0x48 -> instruction700(pc);
      case 0x4A -> instruction701(pc);
      case 0x4B -> instruction702(pc);
      case 0x50 -> instruction703(pc);
      case 0x52 -> instruction704(pc);
      case 0x53 -> instruction705(pc);
      case 0x57 -> instruction706(pc);
      case 0x58 -> instruction707(pc);
      case 0x5A -> instruction708(pc);
      case 0x5B -> instruction709(pc);
      case 0x5F -> instruction710(pc);
      case 0x60 -> instruction711(pc);
      case 0x62 -> instruction712(pc);
      case 0x63 -> instruction713(pc);
      case 0x67 -> instruction714(pc);
      case 0x68 -> instruction715(pc);
      case 0x6A -> instruction716(pc);
      case 0x6B -> instruction717(pc);
      case 0x6F -> instruction718(pc);
      case 0x72 -> instruction719(pc);
      case 0x73 -> instruction720(pc);
      case 0x78 -> instruction383(pc);
      case 0x7A -> instruction721(pc);
      case 0xA0, 0xB0 -> instruction722(pc);
      case 0xA1, 0xB1 -> instruction723(pc);
      case 0xA2, 0xB2 -> instruction724(pc);
      case 0xA3, 0xB3 -> instruction725(pc);
      case 0xA8, 0xB8 -> instruction726(pc);
      case 0xA9, 0xB9 -> instruction727(pc);
      case 0xAA, 0xBA -> instruction728(pc);
      case 0xAB, 0xBB -> instruction729(pc);
    }
  }

  private void tableFDCB(int pc, int opcode) {
    switch (opcode) {
      case 0x00 -> instruction814(pc);
      case 0x01 -> instruction815(pc);
      case 0x02 -> instruction816(pc);
      case 0x03 -> instruction817(pc);
      case 0x04 -> instruction818(pc);
      case 0x05 -> instruction819(pc);
      case 0x06 -> instruction820(pc);
      case 0x07 -> instruction821(pc);
      case 0x08 -> instruction822(pc);
      case 0x09 -> instruction823(pc);
      case 0x0A -> instruction824(pc);
      case 0x0B -> instruction825(pc);
      case 0x0C -> instruction826(pc);
      case 0x0D -> instruction827(pc);
      case 0x0E -> instruction828(pc);
      case 0x0F -> instruction829(pc);
      case 0x10 -> instruction830(pc);
      case 0x11 -> instruction831(pc);
      case 0x12 -> instruction832(pc);
      case 0x13 -> instruction833(pc);
      case 0x14 -> instruction834(pc);
      case 0x15 -> instruction835(pc);
      case 0x16 -> instruction836(pc);
      case 0x17 -> instruction837(pc);
      case 0x18 -> instruction838(pc);
      case 0x19 -> instruction839(pc);
      case 0x1A -> instruction840(pc);
      case 0x1B -> instruction841(pc);
      case 0x1C -> instruction842(pc);
      case 0x1D -> instruction843(pc);
      case 0x1E -> instruction844(pc);
      case 0x1F -> instruction845(pc);
      case 0x20 -> instruction846(pc);
      case 0x21 -> instruction847(pc);
      case 0x22 -> instruction848(pc);
      case 0x23 -> instruction849(pc);
      case 0x24 -> instruction850(pc);
      case 0x25 -> instruction851(pc);
      case 0x26 -> instruction852(pc);
      case 0x27 -> instruction853(pc);
      case 0x28 -> instruction854(pc);
      case 0x29 -> instruction855(pc);
      case 0x2A -> instruction856(pc);
      case 0x2B -> instruction857(pc);
      case 0x2C -> instruction858(pc);
      case 0x2D -> instruction859(pc);
      case 0x2E -> instruction860(pc);
      case 0x2F -> instruction861(pc);
      case 0x30 -> instruction862(pc);
      case 0x31 -> instruction863(pc);
      case 0x32 -> instruction864(pc);
      case 0x33 -> instruction865(pc);
      case 0x34 -> instruction866(pc);
      case 0x35 -> instruction867(pc);
      case 0x36 -> instruction868(pc);
      case 0x37 -> instruction869(pc);
      case 0x38 -> instruction870(pc);
      case 0x39 -> instruction871(pc);
      case 0x3A -> instruction872(pc);
      case 0x3B -> instruction873(pc);
      case 0x3C -> instruction874(pc);
      case 0x3D -> instruction875(pc);
      case 0x3E -> instruction876(pc);
      case 0x3F -> instruction877(pc);
      case 0x40, 0x41, 0x42, 0x43, 0x44, 0x45, 0x46, 0x47, 0x48, 0x49, 0x4A, 0x4B, 0x4C, 0x4D, 0x4E, 0x4F, 0x50, 0x51, 0x52, 0x53, 0x54, 0x55, 0x56, 0x57, 0x58, 0x59, 0x5A, 0x5B, 0x5C, 0x5D, 0x5E, 0x5F, 0x60, 0x61, 0x62, 0x63, 0x64, 0x65, 0x66, 0x67, 0x68, 0x69, 0x6A, 0x6B, 0x6C, 0x6D, 0x6E, 0x6F, 0x70, 0x71, 0x72, 0x73, 0x74, 0x75, 0x76, 0x77, 0x78, 0x79, 0x7A, 0x7B, 0x7C, 0x7D, 0x7E, 0x7F -> {}
      case 0x80 -> instruction878(pc);
      case 0x81 -> instruction879(pc);
      case 0x82 -> instruction880(pc);
      case 0x83 -> instruction881(pc);
      case 0x84 -> instruction882(pc);
      case 0x85 -> instruction883(pc);
      case 0x86 -> instruction884(pc);
      case 0x87 -> instruction885(pc);
      case 0x88 -> instruction886(pc);
      case 0x89 -> instruction887(pc);
      case 0x8A -> instruction888(pc);
      case 0x8B -> instruction889(pc);
      case 0x8C -> instruction890(pc);
      case 0x8D -> instruction891(pc);
      case 0x8E -> instruction892(pc);
      case 0x8F -> instruction893(pc);
      case 0x90 -> instruction894(pc);
      case 0x91 -> instruction895(pc);
      case 0x92 -> instruction896(pc);
      case 0x93 -> instruction897(pc);
      case 0x94 -> instruction898(pc);
      case 0x95 -> instruction899(pc);
      case 0x96 -> instruction900(pc);
      case 0x97 -> instruction901(pc);
      case 0x98 -> instruction902(pc);
      case 0x99 -> instruction903(pc);
      case 0x9A -> instruction904(pc);
      case 0x9B -> instruction905(pc);
      case 0x9C -> instruction906(pc);
      case 0x9D -> instruction907(pc);
      case 0x9E -> instruction908(pc);
      case 0x9F -> instruction909(pc);
      case 0xA0 -> instruction910(pc);
      case 0xA1 -> instruction911(pc);
      case 0xA2 -> instruction912(pc);
      case 0xA3 -> instruction913(pc);
      case 0xA4 -> instruction914(pc);
      case 0xA5 -> instruction915(pc);
      case 0xA6 -> instruction916(pc);
      case 0xA7 -> instruction917(pc);
      case 0xA8 -> instruction918(pc);
      case 0xA9 -> instruction919(pc);
      case 0xAA -> instruction920(pc);
      case 0xAB -> instruction921(pc);
      case 0xAC -> instruction922(pc);
      case 0xAD -> instruction923(pc);
      case 0xAE -> instruction924(pc);
      case 0xAF -> instruction925(pc);
      case 0xB0 -> instruction926(pc);
      case 0xB1 -> instruction927(pc);
      case 0xB2 -> instruction928(pc);
      case 0xB3 -> instruction929(pc);
      case 0xB4 -> instruction930(pc);
      case 0xB5 -> instruction931(pc);
      case 0xB6 -> instruction932(pc);
      case 0xB7 -> instruction933(pc);
      case 0xB8 -> instruction934(pc);
      case 0xB9 -> instruction935(pc);
      case 0xBA -> instruction936(pc);
      case 0xBB -> instruction937(pc);
      case 0xBC -> instruction938(pc);
      case 0xBD -> instruction939(pc);
      case 0xBE -> instruction940(pc);
      case 0xBF -> instruction941(pc);
      case 0xC0 -> instruction942(pc);
      case 0xC1 -> instruction943(pc);
      case 0xC2 -> instruction944(pc);
      case 0xC3 -> instruction945(pc);
      case 0xC4 -> instruction946(pc);
      case 0xC5 -> instruction947(pc);
      case 0xC6 -> instruction948(pc);
      case 0xC7 -> instruction949(pc);
      case 0xC8 -> instruction950(pc);
      case 0xC9 -> instruction951(pc);
      case 0xCA -> instruction952(pc);
      case 0xCB -> instruction953(pc);
      case 0xCC -> instruction954(pc);
      case 0xCD -> instruction955(pc);
      case 0xCE -> instruction956(pc);
      case 0xCF -> instruction957(pc);
      case 0xD0 -> instruction958(pc);
      case 0xD1 -> instruction959(pc);
      case 0xD2 -> instruction960(pc);
      case 0xD3 -> instruction961(pc);
      case 0xD4 -> instruction962(pc);
      case 0xD5 -> instruction963(pc);
      case 0xD6 -> instruction964(pc);
      case 0xD7 -> instruction965(pc);
      case 0xD8 -> instruction966(pc);
      case 0xD9 -> instruction967(pc);
      case 0xDA -> instruction968(pc);
      case 0xDB -> instruction969(pc);
      case 0xDC -> instruction970(pc);
      case 0xDD -> instruction971(pc);
      case 0xDE -> instruction972(pc);
      case 0xDF -> instruction973(pc);
      case 0xE0 -> instruction974(pc);
      case 0xE1 -> instruction975(pc);
      case 0xE2 -> instruction976(pc);
      case 0xE3 -> instruction977(pc);
      case 0xE4 -> instruction978(pc);
      case 0xE5 -> instruction979(pc);
      case 0xE6 -> instruction980(pc);
      case 0xE7 -> instruction981(pc);
      case 0xE8 -> instruction982(pc);
      case 0xE9 -> instruction983(pc);
      case 0xEA -> instruction984(pc);
      case 0xEB -> instruction985(pc);
      case 0xEC -> instruction986(pc);
      case 0xED -> instruction987(pc);
      case 0xEE -> instruction988(pc);
      case 0xEF -> instruction989(pc);
      case 0xF0 -> instruction990(pc);
      case 0xF1 -> instruction991(pc);
      case 0xF2 -> instruction992(pc);
      case 0xF3 -> instruction993(pc);
      case 0xF4 -> instruction994(pc);
      case 0xF5 -> instruction995(pc);
      case 0xF6 -> instruction996(pc);
      case 0xF7 -> instruction997(pc);
      case 0xF8 -> instruction998(pc);
      case 0xF9 -> instruction999(pc);
      case 0xFA -> instruction1000(pc);
      case 0xFB -> instruction1001(pc);
      case 0xFC -> instruction1002(pc);
      case 0xFD -> instruction1003(pc);
      case 0xFE -> instruction1004(pc);
      case 0xFF -> instruction1005(pc);
    }
  }

  private void tableFD(int pc, int opcode) {
    switch (opcode) {
      case 0x00, 0x18, 0x20, 0x28, 0x30, 0x31, 0x33, 0x38, 0x3B, 0x76, 0xC0, 0xC2, 0xC3, 0xC8, 0xC9, 0xCA, 0xD0, 0xD2, 0xD3, 0xD8, 0xDA, 0xDD, 0xE0, 0xE2, 0xE8, 0xE9, 0xEA, 0xED, 0xF0, 0xF2, 0xF3, 0xF8, 0xF9, 0xFA, 0xFB, 0xFD -> {}
      case 0x01 -> instruction385(pc);
      case 0x02 -> instruction1(pc);
      case 0x03 -> instruction2(pc);
      case 0x04 -> instruction3(pc);
      case 0x05 -> instruction4(pc);
      case 0x06 -> instruction386(pc);
      case 0x07 -> instruction6(pc);
      case 0x08 -> instruction7(pc);
      case 0x09 -> instruction734(pc);
      case 0x0A -> instruction9(pc);
      case 0x0B -> instruction10(pc);
      case 0x0C -> instruction11(pc);
      case 0x0D -> instruction12(pc);
      case 0x0E -> instruction388(pc);
      case 0x0F -> instruction14(pc);
      case 0x10 -> instruction15(pc);
      case 0x11 -> instruction389(pc);
      case 0x12 -> instruction17(pc);
      case 0x13 -> instruction18(pc);
      case 0x14 -> instruction19(pc);
      case 0x15 -> instruction20(pc);
      case 0x16 -> instruction390(pc);
      case 0x17 -> instruction22(pc);
      case 0x19 -> instruction735(pc);
      case 0x1A -> instruction24(pc);
      case 0x1B -> instruction25(pc);
      case 0x1C -> instruction26(pc);
      case 0x1D -> instruction27(pc);
      case 0x1E -> instruction392(pc);
      case 0x1F -> instruction29(pc);
      case 0x21 -> instruction736(pc);
      case 0x22 -> instruction737(pc);
      case 0x23 -> instruction738(pc);
      case 0x24 -> instruction739(pc);
      case 0x25 -> instruction740(pc);
      case 0x26 -> instruction741(pc);
      case 0x27 -> instruction36(pc);
      case 0x29 -> instruction742(pc);
      case 0x2A -> instruction743(pc);
      case 0x2B -> instruction744(pc);
      case 0x2C -> instruction745(pc);
      case 0x2D -> instruction746(pc);
      case 0x2E -> instruction747(pc);
      case 0x2F -> instruction43(pc);
      case 0x32 -> instruction405(pc);
      case 0x34 -> instruction748(pc);
      case 0x35 -> instruction749(pc);
      case 0x36 -> instruction750(pc);
      case 0x37 -> instruction48(pc);
      case 0x39 -> instruction751(pc);
      case 0x3A -> instruction410(pc);
      case 0x3C -> instruction51(pc);
      case 0x3D -> instruction52(pc);
      case 0x3E -> instruction411(pc);
      case 0x3F -> instruction54(pc);
      case 0x40 -> instruction55(pc);
      case 0x41 -> instruction56(pc);
      case 0x42 -> instruction57(pc);
      case 0x43 -> instruction58(pc);
      case 0x44 -> instruction752(pc);
      case 0x45 -> instruction753(pc);
      case 0x46 -> instruction754(pc);
      case 0x47 -> instruction62(pc);
      case 0x48 -> instruction63(pc);
      case 0x49 -> instruction64(pc);
      case 0x4A -> instruction65(pc);
      case 0x4B -> instruction66(pc);
      case 0x4C -> instruction755(pc);
      case 0x4D -> instruction756(pc);
      case 0x4E -> instruction757(pc);
      case 0x4F -> instruction70(pc);
      case 0x50 -> instruction71(pc);
      case 0x51 -> instruction72(pc);
      case 0x52 -> instruction73(pc);
      case 0x53 -> instruction74(pc);
      case 0x54 -> instruction758(pc);
      case 0x55 -> instruction759(pc);
      case 0x56 -> instruction760(pc);
      case 0x57 -> instruction78(pc);
      case 0x58 -> instruction79(pc);
      case 0x59 -> instruction80(pc);
      case 0x5A -> instruction81(pc);
      case 0x5B -> instruction82(pc);
      case 0x5C -> instruction761(pc);
      case 0x5D -> instruction762(pc);
      case 0x5E -> instruction763(pc);
      case 0x5F -> instruction86(pc);
      case 0x60 -> instruction764(pc);
      case 0x61 -> instruction765(pc);
      case 0x62 -> instruction766(pc);
      case 0x63 -> instruction767(pc);
      case 0x64 -> instruction768(pc);
      case 0x65 -> instruction769(pc);
      case 0x66 -> instruction770(pc);
      case 0x67 -> instruction771(pc);
      case 0x68 -> instruction772(pc);
      case 0x69 -> instruction773(pc);
      case 0x6A -> instruction774(pc);
      case 0x6B -> instruction775(pc);
      case 0x6C -> instruction776(pc);
      case 0x6D -> instruction777(pc);
      case 0x6E -> instruction778(pc);
      case 0x6F -> instruction779(pc);
      case 0x70 -> instruction780(pc);
      case 0x71 -> instruction781(pc);
      case 0x72 -> instruction782(pc);
      case 0x73 -> instruction783(pc);
      case 0x74 -> instruction784(pc);
      case 0x75 -> instruction785(pc);
      case 0x77 -> instruction786(pc);
      case 0x78 -> instruction110(pc);
      case 0x79 -> instruction111(pc);
      case 0x7A -> instruction112(pc);
      case 0x7B -> instruction113(pc);
      case 0x7C -> instruction787(pc);
      case 0x7D -> instruction788(pc);
      case 0x7E -> instruction789(pc);
      case 0x7F -> instruction117(pc);
      case 0x80 -> instruction118(pc);
      case 0x81 -> instruction119(pc);
      case 0x82 -> instruction120(pc);
      case 0x83 -> instruction121(pc);
      case 0x84 -> instruction790(pc);
      case 0x85 -> instruction791(pc);
      case 0x86 -> instruction792(pc);
      case 0x87 -> instruction125(pc);
      case 0x88 -> instruction126(pc);
      case 0x89 -> instruction127(pc);
      case 0x8A -> instruction128(pc);
      case 0x8B -> instruction129(pc);
      case 0x8C -> instruction793(pc);
      case 0x8D -> instruction794(pc);
      case 0x8E -> instruction795(pc);
      case 0x8F -> instruction133(pc);
      case 0x90 -> instruction134(pc);
      case 0x91 -> instruction135(pc);
      case 0x92 -> instruction136(pc);
      case 0x93 -> instruction137(pc);
      case 0x94 -> instruction796(pc);
      case 0x95 -> instruction797(pc);
      case 0x96 -> instruction798(pc);
      case 0x97 -> instruction141(pc);
      case 0x98 -> instruction142(pc);
      case 0x99 -> instruction143(pc);
      case 0x9A -> instruction144(pc);
      case 0x9B -> instruction145(pc);
      case 0x9C -> instruction799(pc);
      case 0x9D -> instruction800(pc);
      case 0x9E -> instruction801(pc);
      case 0x9F -> instruction149(pc);
      case 0xA0 -> instruction150(pc);
      case 0xA1 -> instruction151(pc);
      case 0xA2 -> instruction152(pc);
      case 0xA3 -> instruction153(pc);
      case 0xA4 -> instruction802(pc);
      case 0xA5 -> instruction803(pc);
      case 0xA6 -> instruction804(pc);
      case 0xA7 -> instruction157(pc);
      case 0xA8 -> instruction158(pc);
      case 0xA9 -> instruction159(pc);
      case 0xAA -> instruction160(pc);
      case 0xAB -> instruction161(pc);
      case 0xAC -> instruction805(pc);
      case 0xAD -> instruction806(pc);
      case 0xAE -> instruction807(pc);
      case 0xAF -> instruction165(pc);
      case 0xB0 -> instruction166(pc);
      case 0xB1 -> instruction167(pc);
      case 0xB2 -> instruction168(pc);
      case 0xB3 -> instruction169(pc);
      case 0xB4 -> instruction808(pc);
      case 0xB5 -> instruction809(pc);
      case 0xB6 -> instruction810(pc);
      case 0xB7 -> instruction173(pc);
      case 0xB8 -> instruction174(pc);
      case 0xB9 -> instruction175(pc);
      case 0xBA -> instruction176(pc);
      case 0xBB -> instruction177(pc);
      case 0xBC -> instruction811(pc);
      case 0xBD -> instruction812(pc);
      case 0xBE -> instruction813(pc);
      case 0xBF -> instruction181(pc);
      case 0xC1 -> instruction182(pc);
      case 0xC4 -> instruction474(pc);
      case 0xC5 -> instruction184(pc);
      case 0xC6 -> instruction475(pc);
      case 0xC7, 0xCF, 0xD7, 0xDF, 0xE7, 0xEF, 0xF7, 0xFF -> instruction186(pc);
      case 0xCB -> tableFDCB(pc, peek(pc + 3));
      case 0xCC -> instruction668(pc);
      case 0xCD -> instruction669(pc);
      case 0xCE -> instruction670(pc);
      case 0xD1 -> instruction378(pc);
      case 0xD4 -> instruction671(pc);
      case 0xD5 -> instruction380(pc);
      case 0xD6 -> instruction672(pc);
      case 0xD9 -> instruction382(pc);
      case 0xDB -> instruction383(pc);
      case 0xDC -> instruction673(pc);
      case 0xDE -> instruction674(pc);
      case 0xE1 -> instruction1006(pc);
      case 0xE3 -> instruction1007(pc);
      case 0xE4 -> instruction677(pc);
      case 0xE5 -> instruction1008(pc);
      case 0xE6 -> instruction679(pc);
      case 0xEB -> instruction680(pc);
      case 0xEC -> instruction681(pc);
      case 0xEE -> instruction682(pc);
      case 0xF1 -> instruction683(pc);
      case 0xF4 -> instruction684(pc);
      case 0xF5 -> instruction685(pc);
      case 0xF6 -> instruction686(pc);
      case 0xFC -> instruction687(pc);
      case 0xFE -> instruction688(pc);
    }
  }

  private void table(int pc, int opcode) {
    switch (opcode) {
      case 0x00, 0x18, 0x20, 0x28, 0x30, 0x31, 0x33, 0x38, 0x3B, 0x76, 0xC0, 0xC2, 0xC3, 0xC8, 0xC9, 0xCA, 0xD0, 0xD2, 0xD3, 0xD8, 0xDA, 0xE0, 0xE2, 0xE8, 0xE9, 0xEA, 0xF0, 0xF2, 0xF3, 0xF8, 0xF9, 0xFA, 0xFB -> {}
      case 0x01 -> instruction0(pc);
      case 0x02 -> instruction1(pc);
      case 0x03 -> instruction2(pc);
      case 0x04 -> instruction3(pc);
      case 0x05 -> instruction4(pc);
      case 0x06 -> instruction5(pc);
      case 0x07 -> instruction6(pc);
      case 0x08 -> instruction7(pc);
      case 0x09 -> instruction8(pc);
      case 0x0A -> instruction9(pc);
      case 0x0B -> instruction10(pc);
      case 0x0C -> instruction11(pc);
      case 0x0D -> instruction12(pc);
      case 0x0E -> instruction13(pc);
      case 0x0F -> instruction14(pc);
      case 0x10 -> instruction15(pc);
      case 0x11 -> instruction16(pc);
      case 0x12 -> instruction17(pc);
      case 0x13 -> instruction18(pc);
      case 0x14 -> instruction19(pc);
      case 0x15 -> instruction20(pc);
      case 0x16 -> instruction21(pc);
      case 0x17 -> instruction22(pc);
      case 0x19 -> instruction23(pc);
      case 0x1A -> instruction24(pc);
      case 0x1B -> instruction25(pc);
      case 0x1C -> instruction26(pc);
      case 0x1D -> instruction27(pc);
      case 0x1E -> instruction28(pc);
      case 0x1F -> instruction29(pc);
      case 0x21 -> instruction30(pc);
      case 0x22 -> instruction31(pc);
      case 0x23 -> instruction32(pc);
      case 0x24 -> instruction33(pc);
      case 0x25 -> instruction34(pc);
      case 0x26 -> instruction35(pc);
      case 0x27 -> instruction36(pc);
      case 0x29 -> instruction37(pc);
      case 0x2A -> instruction38(pc);
      case 0x2B -> instruction39(pc);
      case 0x2C -> instruction40(pc);
      case 0x2D -> instruction41(pc);
      case 0x2E -> instruction42(pc);
      case 0x2F -> instruction43(pc);
      case 0x32 -> instruction44(pc);
      case 0x34 -> instruction45(pc);
      case 0x35 -> instruction46(pc);
      case 0x36 -> instruction47(pc);
      case 0x37 -> instruction48(pc);
      case 0x39 -> instruction49(pc);
      case 0x3A -> instruction50(pc);
      case 0x3C -> instruction51(pc);
      case 0x3D -> instruction52(pc);
      case 0x3E -> instruction53(pc);
      case 0x3F -> instruction54(pc);
      case 0x40 -> instruction55(pc);
      case 0x41 -> instruction56(pc);
      case 0x42 -> instruction57(pc);
      case 0x43 -> instruction58(pc);
      case 0x44 -> instruction59(pc);
      case 0x45 -> instruction60(pc);
      case 0x46 -> instruction61(pc);
      case 0x47 -> instruction62(pc);
      case 0x48 -> instruction63(pc);
      case 0x49 -> instruction64(pc);
      case 0x4A -> instruction65(pc);
      case 0x4B -> instruction66(pc);
      case 0x4C -> instruction67(pc);
      case 0x4D -> instruction68(pc);
      case 0x4E -> instruction69(pc);
      case 0x4F -> instruction70(pc);
      case 0x50 -> instruction71(pc);
      case 0x51 -> instruction72(pc);
      case 0x52 -> instruction73(pc);
      case 0x53 -> instruction74(pc);
      case 0x54 -> instruction75(pc);
      case 0x55 -> instruction76(pc);
      case 0x56 -> instruction77(pc);
      case 0x57 -> instruction78(pc);
      case 0x58 -> instruction79(pc);
      case 0x59 -> instruction80(pc);
      case 0x5A -> instruction81(pc);
      case 0x5B -> instruction82(pc);
      case 0x5C -> instruction83(pc);
      case 0x5D -> instruction84(pc);
      case 0x5E -> instruction85(pc);
      case 0x5F -> instruction86(pc);
      case 0x60 -> instruction87(pc);
      case 0x61 -> instruction88(pc);
      case 0x62 -> instruction89(pc);
      case 0x63 -> instruction90(pc);
      case 0x64 -> instruction91(pc);
      case 0x65 -> instruction92(pc);
      case 0x66 -> instruction93(pc);
      case 0x67 -> instruction94(pc);
      case 0x68 -> instruction95(pc);
      case 0x69 -> instruction96(pc);
      case 0x6A -> instruction97(pc);
      case 0x6B -> instruction98(pc);
      case 0x6C -> instruction99(pc);
      case 0x6D -> instruction100(pc);
      case 0x6E -> instruction101(pc);
      case 0x6F -> instruction102(pc);
      case 0x70 -> instruction103(pc);
      case 0x71 -> instruction104(pc);
      case 0x72 -> instruction105(pc);
      case 0x73 -> instruction106(pc);
      case 0x74 -> instruction107(pc);
      case 0x75 -> instruction108(pc);
      case 0x77 -> instruction109(pc);
      case 0x78 -> instruction110(pc);
      case 0x79 -> instruction111(pc);
      case 0x7A -> instruction112(pc);
      case 0x7B -> instruction113(pc);
      case 0x7C -> instruction114(pc);
      case 0x7D -> instruction115(pc);
      case 0x7E -> instruction116(pc);
      case 0x7F -> instruction117(pc);
      case 0x80 -> instruction118(pc);
      case 0x81 -> instruction119(pc);
      case 0x82 -> instruction120(pc);
      case 0x83 -> instruction121(pc);
      case 0x84 -> instruction122(pc);
      case 0x85 -> instruction123(pc);
      case 0x86 -> instruction124(pc);
      case 0x87 -> instruction125(pc);
      case 0x88 -> instruction126(pc);
      case 0x89 -> instruction127(pc);
      case 0x8A -> instruction128(pc);
      case 0x8B -> instruction129(pc);
      case 0x8C -> instruction130(pc);
      case 0x8D -> instruction131(pc);
      case 0x8E -> instruction132(pc);
      case 0x8F -> instruction133(pc);
      case 0x90 -> instruction134(pc);
      case 0x91 -> instruction135(pc);
      case 0x92 -> instruction136(pc);
      case 0x93 -> instruction137(pc);
      case 0x94 -> instruction138(pc);
      case 0x95 -> instruction139(pc);
      case 0x96 -> instruction140(pc);
      case 0x97 -> instruction141(pc);
      case 0x98 -> instruction142(pc);
      case 0x99 -> instruction143(pc);
      case 0x9A -> instruction144(pc);
      case 0x9B -> instruction145(pc);
      case 0x9C -> instruction146(pc);
      case 0x9D -> instruction147(pc);
      case 0x9E -> instruction148(pc);
      case 0x9F -> instruction149(pc);
      case 0xA0 -> instruction150(pc);
      case 0xA1 -> instruction151(pc);
      case 0xA2 -> instruction152(pc);
      case 0xA3 -> instruction153(pc);
      case 0xA4 -> instruction154(pc);
      case 0xA5 -> instruction155(pc);
      case 0xA6 -> instruction156(pc);
      case 0xA7 -> instruction157(pc);
      case 0xA8 -> instruction158(pc);
      case 0xA9 -> instruction159(pc);
      case 0xAA -> instruction160(pc);
      case 0xAB -> instruction161(pc);
      case 0xAC -> instruction162(pc);
      case 0xAD -> instruction163(pc);
      case 0xAE -> instruction164(pc);
      case 0xAF -> instruction165(pc);
      case 0xB0 -> instruction166(pc);
      case 0xB1 -> instruction167(pc);
      case 0xB2 -> instruction168(pc);
      case 0xB3 -> instruction169(pc);
      case 0xB4 -> instruction170(pc);
      case 0xB5 -> instruction171(pc);
      case 0xB6 -> instruction172(pc);
      case 0xB7 -> instruction173(pc);
      case 0xB8 -> instruction174(pc);
      case 0xB9 -> instruction175(pc);
      case 0xBA -> instruction176(pc);
      case 0xBB -> instruction177(pc);
      case 0xBC -> instruction178(pc);
      case 0xBD -> instruction179(pc);
      case 0xBE -> instruction180(pc);
      case 0xBF -> instruction181(pc);
      case 0xC1 -> instruction182(pc);
      case 0xC4 -> instruction183(pc);
      case 0xC5 -> instruction184(pc);
      case 0xC6 -> instruction185(pc);
      case 0xC7, 0xCF, 0xD7, 0xDF, 0xE7, 0xEF, 0xF7, 0xFF -> instruction186(pc);
      case 0xCB -> tableCB(pc, peek(pc + 1));
      case 0xCC -> instruction375(pc);
      case 0xCD -> instruction376(pc);
      case 0xCE -> instruction377(pc);
      case 0xD1 -> instruction378(pc);
      case 0xD4 -> instruction379(pc);
      case 0xD5 -> instruction380(pc);
      case 0xD6 -> instruction381(pc);
      case 0xD9 -> instruction382(pc);
      case 0xDB -> instruction383(pc);
      case 0xDC -> instruction384(pc);
      case 0xDD -> tableDD(pc, peek(pc + 1));
      case 0xDE -> instruction689(pc);
      case 0xE1 -> instruction690(pc);
      case 0xE3 -> instruction691(pc);
      case 0xE4 -> instruction692(pc);
      case 0xE5 -> instruction693(pc);
      case 0xE6 -> instruction694(pc);
      case 0xEB -> instruction680(pc);
      case 0xEC -> instruction695(pc);
      case 0xED -> tableED(pc, peek(pc + 1));
      case 0xEE -> instruction730(pc);
      case 0xF1 -> instruction683(pc);
      case 0xF4 -> instruction731(pc);
      case 0xF5 -> instruction685(pc);
      case 0xF6 -> instruction732(pc);
      case 0xFC -> instruction733(pc);
      case 0xFD -> tableFD(pc, peek(pc + 1));
      case 0xFE -> instruction1009(pc);
    }
  }

  private void instruction0(int pc) {
    long v0 = read(pc + 1);
    long v1 = read(pc + 2);
    b = v1;
    c = v0;
  }

  private void instruction1(int pc) {
    long v0 = a;
    int at1 = walking(b, c, bc());
    store(at1, 0, v0, -1L);
  }

  private void instruction2(int pc) {
    long v0 = c;
    long v1 = b;
    long v2 = add(v0, 0, EVERY_PLANE);
    b = add(v1, 0, carries(v0, 0, v2));
    c = v2;
  }

  private void instruction3(int pc) {
    long v0 = b;
    long v1 = add(v0, 0, EVERY_PLANE);
    b = v1;
  }

  private void instruction4(int pc) {
    long v0 = b;
    long v1 = sub(v0, 0, EVERY_PLANE);
    b = v1;
  }

  private void instruction5(int pc) {
    long v0 = read(pc + 1);
    b = v0;
  }

  private void instruction6(int pc) {
    long v0 = a;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, top(v0));
    a = v2;
    carry = v1;
  }

  private void instruction7(int pc) {
    long v0 = flags();
    long v1 = a;
    long v2 = carryx;
    long v3 = ax;
    a = v3;
    carry = v2 & EVERY_PLANE;
    ax = v1;
    carryx = v0;
  }

  private void instruction8(int pc) {
    long v0 = c;
    long v1 = b;
    long v2 = l;
    long v3 = h;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction9(int pc) {
    int at0 = walking(b, c, bc());
    long v1 = load(at0, 0);
    a = v1;
  }

  private void instruction10(int pc) {
    long v0 = c;
    long v1 = b;
    long v2 = sub(v0, 0, EVERY_PLANE);
    b = sub(v1, 0, borrows(v0, 0, v2));
    c = v2;
  }

  private void instruction11(int pc) {
    long v0 = c;
    long v1 = add(v0, 0, EVERY_PLANE);
    c = v1;
  }

  private void instruction12(int pc) {
    long v0 = c;
    long v1 = sub(v0, 0, EVERY_PLANE);
    c = v1;
  }

  private void instruction13(int pc) {
    long v0 = read(pc + 1);
    c = v0;
  }

  private void instruction14(int pc) {
    long v0 = a;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, bottom(v0));
    a = v2;
    carry = v1;
  }

  private void instruction15(int pc) {
    b = sub(b, 0, EVERY_PLANE);
  }

  private void instruction16(int pc) {
    long v0 = read(pc + 1);
    long v1 = read(pc + 2);
    d = v1;
    e = v0;
  }

  private void instruction17(int pc) {
    long v0 = a;
    int at1 = walking(d, e, de());
    store(at1, 0, v0, -1L);
  }

  private void instruction18(int pc) {
    long v0 = e;
    long v1 = d;
    long v2 = add(v0, 0, EVERY_PLANE);
    d = add(v1, 0, carries(v0, 0, v2));
    e = v2;
  }

  private void instruction19(int pc) {
    long v0 = d;
    long v1 = add(v0, 0, EVERY_PLANE);
    d = v1;
  }

  private void instruction20(int pc) {
    long v0 = d;
    long v1 = sub(v0, 0, EVERY_PLANE);
    d = v1;
  }

  private void instruction21(int pc) {
    long v0 = read(pc + 1);
    d = v0;
  }

  private void instruction22(int pc) {
    long v0 = a;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, carry);
    a = v2;
    carry = v1;
  }

  private void instruction23(int pc) {
    long v0 = e;
    long v1 = d;
    long v2 = l;
    long v3 = h;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction24(int pc) {
    int at0 = walking(d, e, de());
    long v1 = load(at0, 0);
    a = v1;
  }

  private void instruction25(int pc) {
    long v0 = e;
    long v1 = d;
    long v2 = sub(v0, 0, EVERY_PLANE);
    d = sub(v1, 0, borrows(v0, 0, v2));
    e = v2;
  }

  private void instruction26(int pc) {
    long v0 = e;
    long v1 = add(v0, 0, EVERY_PLANE);
    e = v1;
  }

  private void instruction27(int pc) {
    long v0 = e;
    long v1 = sub(v0, 0, EVERY_PLANE);
    e = v1;
  }

  private void instruction28(int pc) {
    long v0 = read(pc + 1);
    e = v0;
  }

  private void instruction29(int pc) {
    long v0 = a;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, carry);
    a = v2;
    carry = v1;
  }

  private void instruction30(int pc) {
    long v0 = read(pc + 1);
    long v1 = read(pc + 2);
    h = v1;
    l = v0;
  }

  private void instruction31(int pc) {
    long v0 = l;
    long v1 = h;
    int at2 = at(read(pc + 2), read(pc + 1));
    store(at2, 0, v0, -1L);
    store(at2, 1, v1, -1L);
  }

  private void instruction32(int pc) {
    long v0 = l;
    long v1 = h;
    long v2 = add(v0, 0, EVERY_PLANE);
    h = add(v1, 0, carries(v0, 0, v2));
    l = v2;
  }

  private void instruction33(int pc) {
    long v0 = h;
    long v1 = add(v0, 0, EVERY_PLANE);
    h = v1;
  }

  private void instruction34(int pc) {
    long v0 = h;
    long v1 = sub(v0, 0, EVERY_PLANE);
    h = v1;
  }

  private void instruction35(int pc) {
    long v0 = read(pc + 1);
    h = v0;
  }

  private void instruction36(int pc) {
    long v0 = a;
    long v1 = daaCarries(v0, carry);
    long v2 = daa(v0, carry, machineF());
    a = v2;
    carry = v1;
  }

  private void instruction37(int pc) {
    long v0 = l;
    long v1 = h;
    long v2 = l;
    long v3 = h;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction38(int pc) {
    int at0 = at(read(pc + 2), read(pc + 1));
    long v1 = load(at0, 0);
    long v2 = load(at0, 1);
    h = v2;
    l = v1;
  }

  private void instruction39(int pc) {
    long v0 = l;
    long v1 = h;
    long v2 = sub(v0, 0, EVERY_PLANE);
    h = sub(v1, 0, borrows(v0, 0, v2));
    l = v2;
  }

  private void instruction40(int pc) {
    long v0 = l;
    long v1 = add(v0, 0, EVERY_PLANE);
    l = v1;
  }

  private void instruction41(int pc) {
    long v0 = l;
    long v1 = sub(v0, 0, EVERY_PLANE);
    l = v1;
  }

  private void instruction42(int pc) {
    long v0 = read(pc + 1);
    l = v0;
  }

  private void instruction43(int pc) {
    long v0 = a;
    long v1 = ~v0;
    a = v1;
  }

  private void instruction44(int pc) {
    long v0 = a;
    int at1 = at(read(pc + 2), read(pc + 1));
    store(at1, 0, v0, -1L);
  }

  private void instruction45(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = add(v1, 0, EVERY_PLANE);
    store(at0, 0, v2, -1L);
  }

  private void instruction46(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = sub(v1, 0, EVERY_PLANE);
    store(at0, 0, v2, -1L);
  }

  private void instruction47(int pc) {
    long v0 = read(pc + 1);
    int at1 = walking(h, l, hl());
    store(at1, 0, v0, -1L);
  }

  private void instruction48(int pc) {
    carry = EVERY_PLANE;
  }

  private void instruction49(int pc) {
    long v0 = inEveryPlane(sp());
    long v1 = inEveryPlane(sp() >> 8);
    long v2 = l;
    long v3 = h;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction50(int pc) {
    int at0 = at(read(pc + 2), read(pc + 1));
    long v1 = load(at0, 0);
    a = v1;
  }

  private void instruction51(int pc) {
    long v0 = a;
    long v1 = add(v0, 0, EVERY_PLANE);
    a = v1;
  }

  private void instruction52(int pc) {
    long v0 = a;
    long v1 = sub(v0, 0, EVERY_PLANE);
    a = v1;
  }

  private void instruction53(int pc) {
    long v0 = read(pc + 1);
    a = v0;
  }

  private void instruction54(int pc) {
    carry ^= EVERY_PLANE;
  }

  private void instruction55(int pc) {
    long v0 = b;
    b = v0;
  }

  private void instruction56(int pc) {
    long v0 = c;
    b = v0;
  }

  private void instruction57(int pc) {
    long v0 = d;
    b = v0;
  }

  private void instruction58(int pc) {
    long v0 = e;
    b = v0;
  }

  private void instruction59(int pc) {
    long v0 = h;
    b = v0;
  }

  private void instruction60(int pc) {
    long v0 = l;
    b = v0;
  }

  private void instruction61(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    b = v1;
  }

  private void instruction62(int pc) {
    long v0 = a;
    b = v0;
  }

  private void instruction63(int pc) {
    long v0 = b;
    c = v0;
  }

  private void instruction64(int pc) {
    long v0 = c;
    c = v0;
  }

  private void instruction65(int pc) {
    long v0 = d;
    c = v0;
  }

  private void instruction66(int pc) {
    long v0 = e;
    c = v0;
  }

  private void instruction67(int pc) {
    long v0 = h;
    c = v0;
  }

  private void instruction68(int pc) {
    long v0 = l;
    c = v0;
  }

  private void instruction69(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    c = v1;
  }

  private void instruction70(int pc) {
    long v0 = a;
    c = v0;
  }

  private void instruction71(int pc) {
    long v0 = b;
    d = v0;
  }

  private void instruction72(int pc) {
    long v0 = c;
    d = v0;
  }

  private void instruction73(int pc) {
    long v0 = d;
    d = v0;
  }

  private void instruction74(int pc) {
    long v0 = e;
    d = v0;
  }

  private void instruction75(int pc) {
    long v0 = h;
    d = v0;
  }

  private void instruction76(int pc) {
    long v0 = l;
    d = v0;
  }

  private void instruction77(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    d = v1;
  }

  private void instruction78(int pc) {
    long v0 = a;
    d = v0;
  }

  private void instruction79(int pc) {
    long v0 = b;
    e = v0;
  }

  private void instruction80(int pc) {
    long v0 = c;
    e = v0;
  }

  private void instruction81(int pc) {
    long v0 = d;
    e = v0;
  }

  private void instruction82(int pc) {
    long v0 = e;
    e = v0;
  }

  private void instruction83(int pc) {
    long v0 = h;
    e = v0;
  }

  private void instruction84(int pc) {
    long v0 = l;
    e = v0;
  }

  private void instruction85(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    e = v1;
  }

  private void instruction86(int pc) {
    long v0 = a;
    e = v0;
  }

  private void instruction87(int pc) {
    long v0 = b;
    h = v0;
  }

  private void instruction88(int pc) {
    long v0 = c;
    h = v0;
  }

  private void instruction89(int pc) {
    long v0 = d;
    h = v0;
  }

  private void instruction90(int pc) {
    long v0 = e;
    h = v0;
  }

  private void instruction91(int pc) {
    long v0 = h;
    h = v0;
  }

  private void instruction92(int pc) {
    long v0 = l;
    h = v0;
  }

  private void instruction93(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    h = v1;
  }

  private void instruction94(int pc) {
    long v0 = a;
    h = v0;
  }

  private void instruction95(int pc) {
    long v0 = b;
    l = v0;
  }

  private void instruction96(int pc) {
    long v0 = c;
    l = v0;
  }

  private void instruction97(int pc) {
    long v0 = d;
    l = v0;
  }

  private void instruction98(int pc) {
    long v0 = e;
    l = v0;
  }

  private void instruction99(int pc) {
    long v0 = h;
    l = v0;
  }

  private void instruction100(int pc) {
    long v0 = l;
    l = v0;
  }

  private void instruction101(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    l = v1;
  }

  private void instruction102(int pc) {
    long v0 = a;
    l = v0;
  }

  private void instruction103(int pc) {
    long v0 = b;
    int at1 = walking(h, l, hl());
    store(at1, 0, v0, -1L);
  }

  private void instruction104(int pc) {
    long v0 = c;
    int at1 = walking(h, l, hl());
    store(at1, 0, v0, -1L);
  }

  private void instruction105(int pc) {
    long v0 = d;
    int at1 = walking(h, l, hl());
    store(at1, 0, v0, -1L);
  }

  private void instruction106(int pc) {
    long v0 = e;
    int at1 = walking(h, l, hl());
    store(at1, 0, v0, -1L);
  }

  private void instruction107(int pc) {
    long v0 = h;
    int at1 = walking(h, l, hl());
    store(at1, 0, v0, -1L);
  }

  private void instruction108(int pc) {
    long v0 = l;
    int at1 = walking(h, l, hl());
    store(at1, 0, v0, -1L);
  }

  private void instruction109(int pc) {
    long v0 = a;
    int at1 = walking(h, l, hl());
    store(at1, 0, v0, -1L);
  }

  private void instruction110(int pc) {
    long v0 = b;
    a = v0;
  }

  private void instruction111(int pc) {
    long v0 = c;
    a = v0;
  }

  private void instruction112(int pc) {
    long v0 = d;
    a = v0;
  }

  private void instruction113(int pc) {
    long v0 = e;
    a = v0;
  }

  private void instruction114(int pc) {
    long v0 = h;
    a = v0;
  }

  private void instruction115(int pc) {
    long v0 = l;
    a = v0;
  }

  private void instruction116(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    a = v1;
  }

  private void instruction117(int pc) {
    long v0 = a;
    a = v0;
  }

  private void instruction118(int pc) {
    long v0 = b;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction119(int pc) {
    long v0 = c;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction120(int pc) {
    long v0 = d;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction121(int pc) {
    long v0 = e;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction122(int pc) {
    long v0 = h;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction123(int pc) {
    long v0 = l;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction124(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = add(a, v1, 0);
    carry = carries(a, v1, v2);
    a = v2;
  }

  private void instruction125(int pc) {
    long v0 = a;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction126(int pc) {
    long v0 = b;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction127(int pc) {
    long v0 = c;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction128(int pc) {
    long v0 = d;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction129(int pc) {
    long v0 = e;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction130(int pc) {
    long v0 = h;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction131(int pc) {
    long v0 = l;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction132(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = add(a, v1, carry);
    carry = carries(a, v1, v2);
    a = v2;
  }

  private void instruction133(int pc) {
    long v0 = a;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction134(int pc) {
    long v0 = b;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction135(int pc) {
    long v0 = c;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction136(int pc) {
    long v0 = d;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction137(int pc) {
    long v0 = e;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction138(int pc) {
    long v0 = h;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction139(int pc) {
    long v0 = l;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction140(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = sub(a, v1, 0);
    carry = borrows(a, v1, v2);
    a = v2;
  }

  private void instruction141(int pc) {
    long v0 = a;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction142(int pc) {
    long v0 = b;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction143(int pc) {
    long v0 = c;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction144(int pc) {
    long v0 = d;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction145(int pc) {
    long v0 = e;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction146(int pc) {
    long v0 = h;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction147(int pc) {
    long v0 = l;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction148(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = sub(a, v1, carry);
    carry = borrows(a, v1, v2);
    a = v2;
  }

  private void instruction149(int pc) {
    long v0 = a;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction150(int pc) {
    long v0 = b;
    a = a & v0;
    carry = 0;
  }

  private void instruction151(int pc) {
    long v0 = c;
    a = a & v0;
    carry = 0;
  }

  private void instruction152(int pc) {
    long v0 = d;
    a = a & v0;
    carry = 0;
  }

  private void instruction153(int pc) {
    long v0 = e;
    a = a & v0;
    carry = 0;
  }

  private void instruction154(int pc) {
    long v0 = h;
    a = a & v0;
    carry = 0;
  }

  private void instruction155(int pc) {
    long v0 = l;
    a = a & v0;
    carry = 0;
  }

  private void instruction156(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    a = a & v1;
    carry = 0;
  }

  private void instruction157(int pc) {
    long v0 = a;
    a = a & v0;
    carry = 0;
  }

  private void instruction158(int pc) {
    long v0 = b;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction159(int pc) {
    long v0 = c;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction160(int pc) {
    long v0 = d;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction161(int pc) {
    long v0 = e;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction162(int pc) {
    long v0 = h;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction163(int pc) {
    long v0 = l;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction164(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    a = a ^ v1;
    carry = 0;
  }

  private void instruction165(int pc) {
    long v0 = a;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction166(int pc) {
    long v0 = b;
    a = a | v0;
    carry = 0;
  }

  private void instruction167(int pc) {
    long v0 = c;
    a = a | v0;
    carry = 0;
  }

  private void instruction168(int pc) {
    long v0 = d;
    a = a | v0;
    carry = 0;
  }

  private void instruction169(int pc) {
    long v0 = e;
    a = a | v0;
    carry = 0;
  }

  private void instruction170(int pc) {
    long v0 = h;
    a = a | v0;
    carry = 0;
  }

  private void instruction171(int pc) {
    long v0 = l;
    a = a | v0;
    carry = 0;
  }

  private void instruction172(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    a = a | v1;
    carry = 0;
  }

  private void instruction173(int pc) {
    long v0 = a;
    a = a | v0;
    carry = 0;
  }

  private void instruction174(int pc) {
    long v0 = b;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction175(int pc) {
    long v0 = c;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction176(int pc) {
    long v0 = d;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction177(int pc) {
    long v0 = e;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction178(int pc) {
    long v0 = h;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction179(int pc) {
    long v0 = l;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction180(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = sub(a, v1, 0);
    carry = borrows(a, v1, v2);
  }

  private void instruction181(int pc) {
    long v0 = a;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction182(int pc) {
    long v0 = load(sp(), 0);
    long v1 = load(sp(), 1);
    b = v1;
    c = v0;
  }

  private void instruction183(int pc) {
    push(inEveryPlane(pc + 3 >> 8), inEveryPlane(pc + 3), machineFlag(64) ? 0L : -1L);
  }

  private void instruction184(int pc) {
    long v0 = c;
    long v1 = b;
    push(v1, v0, -1L);
  }

  private void instruction185(int pc) {
    long v0 = read(pc + 1);
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction186(int pc) {
    push(inEveryPlane(pc + 1 >> 8), inEveryPlane(pc + 1), -1L);
  }

  private void instruction187(int pc) {
    long v0 = b;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, top(v0));
    b = v2;
    carry = v1;
  }

  private void instruction188(int pc) {
    long v0 = c;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, top(v0));
    c = v2;
    carry = v1;
  }

  private void instruction189(int pc) {
    long v0 = d;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, top(v0));
    d = v2;
    carry = v1;
  }

  private void instruction190(int pc) {
    long v0 = e;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, top(v0));
    e = v2;
    carry = v1;
  }

  private void instruction191(int pc) {
    long v0 = h;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, top(v0));
    h = v2;
    carry = v1;
  }

  private void instruction192(int pc) {
    long v0 = l;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, top(v0));
    l = v2;
    carry = v1;
  }

  private void instruction193(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = top(v1);
    long v3 = shiftedLeft(v1, top(v1));
    store(at0, 0, v3, -1L);
    carry = v2;
  }

  private void instruction194(int pc) {
    long v0 = b;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, bottom(v0));
    b = v2;
    carry = v1;
  }

  private void instruction195(int pc) {
    long v0 = c;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, bottom(v0));
    c = v2;
    carry = v1;
  }

  private void instruction196(int pc) {
    long v0 = d;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, bottom(v0));
    d = v2;
    carry = v1;
  }

  private void instruction197(int pc) {
    long v0 = e;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, bottom(v0));
    e = v2;
    carry = v1;
  }

  private void instruction198(int pc) {
    long v0 = h;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, bottom(v0));
    h = v2;
    carry = v1;
  }

  private void instruction199(int pc) {
    long v0 = l;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, bottom(v0));
    l = v2;
    carry = v1;
  }

  private void instruction200(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = bottom(v1);
    long v3 = shiftedRight(v1, bottom(v1));
    store(at0, 0, v3, -1L);
    carry = v2;
  }

  private void instruction201(int pc) {
    long v0 = b;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, carry);
    b = v2;
    carry = v1;
  }

  private void instruction202(int pc) {
    long v0 = c;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, carry);
    c = v2;
    carry = v1;
  }

  private void instruction203(int pc) {
    long v0 = d;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, carry);
    d = v2;
    carry = v1;
  }

  private void instruction204(int pc) {
    long v0 = e;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, carry);
    e = v2;
    carry = v1;
  }

  private void instruction205(int pc) {
    long v0 = h;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, carry);
    h = v2;
    carry = v1;
  }

  private void instruction206(int pc) {
    long v0 = l;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, carry);
    l = v2;
    carry = v1;
  }

  private void instruction207(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = top(v1);
    long v3 = shiftedLeft(v1, carry);
    store(at0, 0, v3, -1L);
    carry = v2;
  }

  private void instruction208(int pc) {
    long v0 = b;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, carry);
    b = v2;
    carry = v1;
  }

  private void instruction209(int pc) {
    long v0 = c;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, carry);
    c = v2;
    carry = v1;
  }

  private void instruction210(int pc) {
    long v0 = d;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, carry);
    d = v2;
    carry = v1;
  }

  private void instruction211(int pc) {
    long v0 = e;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, carry);
    e = v2;
    carry = v1;
  }

  private void instruction212(int pc) {
    long v0 = h;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, carry);
    h = v2;
    carry = v1;
  }

  private void instruction213(int pc) {
    long v0 = l;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, carry);
    l = v2;
    carry = v1;
  }

  private void instruction214(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = bottom(v1);
    long v3 = shiftedRight(v1, carry);
    store(at0, 0, v3, -1L);
    carry = v2;
  }

  private void instruction215(int pc) {
    long v0 = b;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, 0);
    b = v2;
    carry = v1;
  }

  private void instruction216(int pc) {
    long v0 = c;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, 0);
    c = v2;
    carry = v1;
  }

  private void instruction217(int pc) {
    long v0 = d;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, 0);
    d = v2;
    carry = v1;
  }

  private void instruction218(int pc) {
    long v0 = e;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, 0);
    e = v2;
    carry = v1;
  }

  private void instruction219(int pc) {
    long v0 = h;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, 0);
    h = v2;
    carry = v1;
  }

  private void instruction220(int pc) {
    long v0 = l;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, 0);
    l = v2;
    carry = v1;
  }

  private void instruction221(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = top(v1);
    long v3 = shiftedLeft(v1, 0);
    store(at0, 0, v3, -1L);
    carry = v2;
  }

  private void instruction222(int pc) {
    long v0 = a;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, 0);
    a = v2;
    carry = v1;
  }

  private void instruction223(int pc) {
    long v0 = b;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, top(v0));
    b = v2;
    carry = v1;
  }

  private void instruction224(int pc) {
    long v0 = c;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, top(v0));
    c = v2;
    carry = v1;
  }

  private void instruction225(int pc) {
    long v0 = d;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, top(v0));
    d = v2;
    carry = v1;
  }

  private void instruction226(int pc) {
    long v0 = e;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, top(v0));
    e = v2;
    carry = v1;
  }

  private void instruction227(int pc) {
    long v0 = h;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, top(v0));
    h = v2;
    carry = v1;
  }

  private void instruction228(int pc) {
    long v0 = l;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, top(v0));
    l = v2;
    carry = v1;
  }

  private void instruction229(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = bottom(v1);
    long v3 = shiftedRight(v1, top(v1));
    store(at0, 0, v3, -1L);
    carry = v2;
  }

  private void instruction230(int pc) {
    long v0 = a;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, top(v0));
    a = v2;
    carry = v1;
  }

  private void instruction231(int pc) {
    long v0 = b;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, EVERY_PLANE);
    b = v2;
    carry = v1;
  }

  private void instruction232(int pc) {
    long v0 = c;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, EVERY_PLANE);
    c = v2;
    carry = v1;
  }

  private void instruction233(int pc) {
    long v0 = d;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, EVERY_PLANE);
    d = v2;
    carry = v1;
  }

  private void instruction234(int pc) {
    long v0 = e;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, EVERY_PLANE);
    e = v2;
    carry = v1;
  }

  private void instruction235(int pc) {
    long v0 = h;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, EVERY_PLANE);
    h = v2;
    carry = v1;
  }

  private void instruction236(int pc) {
    long v0 = l;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, EVERY_PLANE);
    l = v2;
    carry = v1;
  }

  private void instruction237(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = top(v1);
    long v3 = shiftedLeft(v1, EVERY_PLANE);
    store(at0, 0, v3, -1L);
    carry = v2;
  }

  private void instruction238(int pc) {
    long v0 = a;
    long v1 = top(v0);
    long v2 = shiftedLeft(v0, EVERY_PLANE);
    a = v2;
    carry = v1;
  }

  private void instruction239(int pc) {
    long v0 = b;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, 0);
    b = v2;
    carry = v1;
  }

  private void instruction240(int pc) {
    long v0 = c;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, 0);
    c = v2;
    carry = v1;
  }

  private void instruction241(int pc) {
    long v0 = d;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, 0);
    d = v2;
    carry = v1;
  }

  private void instruction242(int pc) {
    long v0 = e;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, 0);
    e = v2;
    carry = v1;
  }

  private void instruction243(int pc) {
    long v0 = h;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, 0);
    h = v2;
    carry = v1;
  }

  private void instruction244(int pc) {
    long v0 = l;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, 0);
    l = v2;
    carry = v1;
  }

  private void instruction245(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = bottom(v1);
    long v3 = shiftedRight(v1, 0);
    store(at0, 0, v3, -1L);
    carry = v2;
  }

  private void instruction246(int pc) {
    long v0 = a;
    long v1 = bottom(v0);
    long v2 = shiftedRight(v0, 0);
    a = v2;
    carry = v1;
  }

  private void instruction247(int pc) {
    long v0 = b;
    long v1 = v0 & inEveryPlane(254);
    b = v1;
  }

  private void instruction248(int pc) {
    long v0 = c;
    long v1 = v0 & inEveryPlane(254);
    c = v1;
  }

  private void instruction249(int pc) {
    long v0 = d;
    long v1 = v0 & inEveryPlane(254);
    d = v1;
  }

  private void instruction250(int pc) {
    long v0 = e;
    long v1 = v0 & inEveryPlane(254);
    e = v1;
  }

  private void instruction251(int pc) {
    long v0 = h;
    long v1 = v0 & inEveryPlane(254);
    h = v1;
  }

  private void instruction252(int pc) {
    long v0 = l;
    long v1 = v0 & inEveryPlane(254);
    l = v1;
  }

  private void instruction253(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 & inEveryPlane(254);
    store(at0, 0, v2, -1L);
  }

  private void instruction254(int pc) {
    long v0 = a;
    long v1 = v0 & inEveryPlane(254);
    a = v1;
  }

  private void instruction255(int pc) {
    long v0 = b;
    long v1 = v0 & inEveryPlane(253);
    b = v1;
  }

  private void instruction256(int pc) {
    long v0 = c;
    long v1 = v0 & inEveryPlane(253);
    c = v1;
  }

  private void instruction257(int pc) {
    long v0 = d;
    long v1 = v0 & inEveryPlane(253);
    d = v1;
  }

  private void instruction258(int pc) {
    long v0 = e;
    long v1 = v0 & inEveryPlane(253);
    e = v1;
  }

  private void instruction259(int pc) {
    long v0 = h;
    long v1 = v0 & inEveryPlane(253);
    h = v1;
  }

  private void instruction260(int pc) {
    long v0 = l;
    long v1 = v0 & inEveryPlane(253);
    l = v1;
  }

  private void instruction261(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 & inEveryPlane(253);
    store(at0, 0, v2, -1L);
  }

  private void instruction262(int pc) {
    long v0 = a;
    long v1 = v0 & inEveryPlane(253);
    a = v1;
  }

  private void instruction263(int pc) {
    long v0 = b;
    long v1 = v0 & inEveryPlane(251);
    b = v1;
  }

  private void instruction264(int pc) {
    long v0 = c;
    long v1 = v0 & inEveryPlane(251);
    c = v1;
  }

  private void instruction265(int pc) {
    long v0 = d;
    long v1 = v0 & inEveryPlane(251);
    d = v1;
  }

  private void instruction266(int pc) {
    long v0 = e;
    long v1 = v0 & inEveryPlane(251);
    e = v1;
  }

  private void instruction267(int pc) {
    long v0 = h;
    long v1 = v0 & inEveryPlane(251);
    h = v1;
  }

  private void instruction268(int pc) {
    long v0 = l;
    long v1 = v0 & inEveryPlane(251);
    l = v1;
  }

  private void instruction269(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 & inEveryPlane(251);
    store(at0, 0, v2, -1L);
  }

  private void instruction270(int pc) {
    long v0 = a;
    long v1 = v0 & inEveryPlane(251);
    a = v1;
  }

  private void instruction271(int pc) {
    long v0 = b;
    long v1 = v0 & inEveryPlane(247);
    b = v1;
  }

  private void instruction272(int pc) {
    long v0 = c;
    long v1 = v0 & inEveryPlane(247);
    c = v1;
  }

  private void instruction273(int pc) {
    long v0 = d;
    long v1 = v0 & inEveryPlane(247);
    d = v1;
  }

  private void instruction274(int pc) {
    long v0 = e;
    long v1 = v0 & inEveryPlane(247);
    e = v1;
  }

  private void instruction275(int pc) {
    long v0 = h;
    long v1 = v0 & inEveryPlane(247);
    h = v1;
  }

  private void instruction276(int pc) {
    long v0 = l;
    long v1 = v0 & inEveryPlane(247);
    l = v1;
  }

  private void instruction277(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 & inEveryPlane(247);
    store(at0, 0, v2, -1L);
  }

  private void instruction278(int pc) {
    long v0 = a;
    long v1 = v0 & inEveryPlane(247);
    a = v1;
  }

  private void instruction279(int pc) {
    long v0 = b;
    long v1 = v0 & inEveryPlane(239);
    b = v1;
  }

  private void instruction280(int pc) {
    long v0 = c;
    long v1 = v0 & inEveryPlane(239);
    c = v1;
  }

  private void instruction281(int pc) {
    long v0 = d;
    long v1 = v0 & inEveryPlane(239);
    d = v1;
  }

  private void instruction282(int pc) {
    long v0 = e;
    long v1 = v0 & inEveryPlane(239);
    e = v1;
  }

  private void instruction283(int pc) {
    long v0 = h;
    long v1 = v0 & inEveryPlane(239);
    h = v1;
  }

  private void instruction284(int pc) {
    long v0 = l;
    long v1 = v0 & inEveryPlane(239);
    l = v1;
  }

  private void instruction285(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 & inEveryPlane(239);
    store(at0, 0, v2, -1L);
  }

  private void instruction286(int pc) {
    long v0 = a;
    long v1 = v0 & inEveryPlane(239);
    a = v1;
  }

  private void instruction287(int pc) {
    long v0 = b;
    long v1 = v0 & inEveryPlane(223);
    b = v1;
  }

  private void instruction288(int pc) {
    long v0 = c;
    long v1 = v0 & inEveryPlane(223);
    c = v1;
  }

  private void instruction289(int pc) {
    long v0 = d;
    long v1 = v0 & inEveryPlane(223);
    d = v1;
  }

  private void instruction290(int pc) {
    long v0 = e;
    long v1 = v0 & inEveryPlane(223);
    e = v1;
  }

  private void instruction291(int pc) {
    long v0 = h;
    long v1 = v0 & inEveryPlane(223);
    h = v1;
  }

  private void instruction292(int pc) {
    long v0 = l;
    long v1 = v0 & inEveryPlane(223);
    l = v1;
  }

  private void instruction293(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 & inEveryPlane(223);
    store(at0, 0, v2, -1L);
  }

  private void instruction294(int pc) {
    long v0 = a;
    long v1 = v0 & inEveryPlane(223);
    a = v1;
  }

  private void instruction295(int pc) {
    long v0 = b;
    long v1 = v0 & inEveryPlane(191);
    b = v1;
  }

  private void instruction296(int pc) {
    long v0 = c;
    long v1 = v0 & inEveryPlane(191);
    c = v1;
  }

  private void instruction297(int pc) {
    long v0 = d;
    long v1 = v0 & inEveryPlane(191);
    d = v1;
  }

  private void instruction298(int pc) {
    long v0 = e;
    long v1 = v0 & inEveryPlane(191);
    e = v1;
  }

  private void instruction299(int pc) {
    long v0 = h;
    long v1 = v0 & inEveryPlane(191);
    h = v1;
  }

  private void instruction300(int pc) {
    long v0 = l;
    long v1 = v0 & inEveryPlane(191);
    l = v1;
  }

  private void instruction301(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 & inEveryPlane(191);
    store(at0, 0, v2, -1L);
  }

  private void instruction302(int pc) {
    long v0 = a;
    long v1 = v0 & inEveryPlane(191);
    a = v1;
  }

  private void instruction303(int pc) {
    long v0 = b;
    long v1 = v0 & inEveryPlane(127);
    b = v1;
  }

  private void instruction304(int pc) {
    long v0 = c;
    long v1 = v0 & inEveryPlane(127);
    c = v1;
  }

  private void instruction305(int pc) {
    long v0 = d;
    long v1 = v0 & inEveryPlane(127);
    d = v1;
  }

  private void instruction306(int pc) {
    long v0 = e;
    long v1 = v0 & inEveryPlane(127);
    e = v1;
  }

  private void instruction307(int pc) {
    long v0 = h;
    long v1 = v0 & inEveryPlane(127);
    h = v1;
  }

  private void instruction308(int pc) {
    long v0 = l;
    long v1 = v0 & inEveryPlane(127);
    l = v1;
  }

  private void instruction309(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 & inEveryPlane(127);
    store(at0, 0, v2, -1L);
  }

  private void instruction310(int pc) {
    long v0 = a;
    long v1 = v0 & inEveryPlane(127);
    a = v1;
  }

  private void instruction311(int pc) {
    long v0 = b;
    long v1 = v0 | inEveryPlane(1);
    b = v1;
  }

  private void instruction312(int pc) {
    long v0 = c;
    long v1 = v0 | inEveryPlane(1);
    c = v1;
  }

  private void instruction313(int pc) {
    long v0 = d;
    long v1 = v0 | inEveryPlane(1);
    d = v1;
  }

  private void instruction314(int pc) {
    long v0 = e;
    long v1 = v0 | inEveryPlane(1);
    e = v1;
  }

  private void instruction315(int pc) {
    long v0 = h;
    long v1 = v0 | inEveryPlane(1);
    h = v1;
  }

  private void instruction316(int pc) {
    long v0 = l;
    long v1 = v0 | inEveryPlane(1);
    l = v1;
  }

  private void instruction317(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 | inEveryPlane(1);
    store(at0, 0, v2, -1L);
  }

  private void instruction318(int pc) {
    long v0 = a;
    long v1 = v0 | inEveryPlane(1);
    a = v1;
  }

  private void instruction319(int pc) {
    long v0 = b;
    long v1 = v0 | inEveryPlane(2);
    b = v1;
  }

  private void instruction320(int pc) {
    long v0 = c;
    long v1 = v0 | inEveryPlane(2);
    c = v1;
  }

  private void instruction321(int pc) {
    long v0 = d;
    long v1 = v0 | inEveryPlane(2);
    d = v1;
  }

  private void instruction322(int pc) {
    long v0 = e;
    long v1 = v0 | inEveryPlane(2);
    e = v1;
  }

  private void instruction323(int pc) {
    long v0 = h;
    long v1 = v0 | inEveryPlane(2);
    h = v1;
  }

  private void instruction324(int pc) {
    long v0 = l;
    long v1 = v0 | inEveryPlane(2);
    l = v1;
  }

  private void instruction325(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 | inEveryPlane(2);
    store(at0, 0, v2, -1L);
  }

  private void instruction326(int pc) {
    long v0 = a;
    long v1 = v0 | inEveryPlane(2);
    a = v1;
  }

  private void instruction327(int pc) {
    long v0 = b;
    long v1 = v0 | inEveryPlane(4);
    b = v1;
  }

  private void instruction328(int pc) {
    long v0 = c;
    long v1 = v0 | inEveryPlane(4);
    c = v1;
  }

  private void instruction329(int pc) {
    long v0 = d;
    long v1 = v0 | inEveryPlane(4);
    d = v1;
  }

  private void instruction330(int pc) {
    long v0 = e;
    long v1 = v0 | inEveryPlane(4);
    e = v1;
  }

  private void instruction331(int pc) {
    long v0 = h;
    long v1 = v0 | inEveryPlane(4);
    h = v1;
  }

  private void instruction332(int pc) {
    long v0 = l;
    long v1 = v0 | inEveryPlane(4);
    l = v1;
  }

  private void instruction333(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 | inEveryPlane(4);
    store(at0, 0, v2, -1L);
  }

  private void instruction334(int pc) {
    long v0 = a;
    long v1 = v0 | inEveryPlane(4);
    a = v1;
  }

  private void instruction335(int pc) {
    long v0 = b;
    long v1 = v0 | inEveryPlane(8);
    b = v1;
  }

  private void instruction336(int pc) {
    long v0 = c;
    long v1 = v0 | inEveryPlane(8);
    c = v1;
  }

  private void instruction337(int pc) {
    long v0 = d;
    long v1 = v0 | inEveryPlane(8);
    d = v1;
  }

  private void instruction338(int pc) {
    long v0 = e;
    long v1 = v0 | inEveryPlane(8);
    e = v1;
  }

  private void instruction339(int pc) {
    long v0 = h;
    long v1 = v0 | inEveryPlane(8);
    h = v1;
  }

  private void instruction340(int pc) {
    long v0 = l;
    long v1 = v0 | inEveryPlane(8);
    l = v1;
  }

  private void instruction341(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 | inEveryPlane(8);
    store(at0, 0, v2, -1L);
  }

  private void instruction342(int pc) {
    long v0 = a;
    long v1 = v0 | inEveryPlane(8);
    a = v1;
  }

  private void instruction343(int pc) {
    long v0 = b;
    long v1 = v0 | inEveryPlane(16);
    b = v1;
  }

  private void instruction344(int pc) {
    long v0 = c;
    long v1 = v0 | inEveryPlane(16);
    c = v1;
  }

  private void instruction345(int pc) {
    long v0 = d;
    long v1 = v0 | inEveryPlane(16);
    d = v1;
  }

  private void instruction346(int pc) {
    long v0 = e;
    long v1 = v0 | inEveryPlane(16);
    e = v1;
  }

  private void instruction347(int pc) {
    long v0 = h;
    long v1 = v0 | inEveryPlane(16);
    h = v1;
  }

  private void instruction348(int pc) {
    long v0 = l;
    long v1 = v0 | inEveryPlane(16);
    l = v1;
  }

  private void instruction349(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 | inEveryPlane(16);
    store(at0, 0, v2, -1L);
  }

  private void instruction350(int pc) {
    long v0 = a;
    long v1 = v0 | inEveryPlane(16);
    a = v1;
  }

  private void instruction351(int pc) {
    long v0 = b;
    long v1 = v0 | inEveryPlane(32);
    b = v1;
  }

  private void instruction352(int pc) {
    long v0 = c;
    long v1 = v0 | inEveryPlane(32);
    c = v1;
  }

  private void instruction353(int pc) {
    long v0 = d;
    long v1 = v0 | inEveryPlane(32);
    d = v1;
  }

  private void instruction354(int pc) {
    long v0 = e;
    long v1 = v0 | inEveryPlane(32);
    e = v1;
  }

  private void instruction355(int pc) {
    long v0 = h;
    long v1 = v0 | inEveryPlane(32);
    h = v1;
  }

  private void instruction356(int pc) {
    long v0 = l;
    long v1 = v0 | inEveryPlane(32);
    l = v1;
  }

  private void instruction357(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 | inEveryPlane(32);
    store(at0, 0, v2, -1L);
  }

  private void instruction358(int pc) {
    long v0 = a;
    long v1 = v0 | inEveryPlane(32);
    a = v1;
  }

  private void instruction359(int pc) {
    long v0 = b;
    long v1 = v0 | inEveryPlane(64);
    b = v1;
  }

  private void instruction360(int pc) {
    long v0 = c;
    long v1 = v0 | inEveryPlane(64);
    c = v1;
  }

  private void instruction361(int pc) {
    long v0 = d;
    long v1 = v0 | inEveryPlane(64);
    d = v1;
  }

  private void instruction362(int pc) {
    long v0 = e;
    long v1 = v0 | inEveryPlane(64);
    e = v1;
  }

  private void instruction363(int pc) {
    long v0 = h;
    long v1 = v0 | inEveryPlane(64);
    h = v1;
  }

  private void instruction364(int pc) {
    long v0 = l;
    long v1 = v0 | inEveryPlane(64);
    l = v1;
  }

  private void instruction365(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 | inEveryPlane(64);
    store(at0, 0, v2, -1L);
  }

  private void instruction366(int pc) {
    long v0 = a;
    long v1 = v0 | inEveryPlane(64);
    a = v1;
  }

  private void instruction367(int pc) {
    long v0 = b;
    long v1 = v0 | inEveryPlane(128);
    b = v1;
  }

  private void instruction368(int pc) {
    long v0 = c;
    long v1 = v0 | inEveryPlane(128);
    c = v1;
  }

  private void instruction369(int pc) {
    long v0 = d;
    long v1 = v0 | inEveryPlane(128);
    d = v1;
  }

  private void instruction370(int pc) {
    long v0 = e;
    long v1 = v0 | inEveryPlane(128);
    e = v1;
  }

  private void instruction371(int pc) {
    long v0 = h;
    long v1 = v0 | inEveryPlane(128);
    h = v1;
  }

  private void instruction372(int pc) {
    long v0 = l;
    long v1 = v0 | inEveryPlane(128);
    l = v1;
  }

  private void instruction373(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    long v2 = v1 | inEveryPlane(128);
    store(at0, 0, v2, -1L);
  }

  private void instruction374(int pc) {
    long v0 = a;
    long v1 = v0 | inEveryPlane(128);
    a = v1;
  }

  private void instruction375(int pc) {
    push(inEveryPlane(pc + 3 >> 8), inEveryPlane(pc + 3), machineFlag(64) ? -1L : 0L);
  }

  private void instruction376(int pc) {
    push(inEveryPlane(pc + 3 >> 8), inEveryPlane(pc + 3), -1L);
  }

  private void instruction377(int pc) {
    long v0 = read(pc + 1);
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction378(int pc) {
    long v0 = load(sp(), 0);
    long v1 = load(sp(), 1);
    d = v1;
    e = v0;
  }

  private void instruction379(int pc) {
    push(inEveryPlane(pc + 3 >> 8), inEveryPlane(pc + 3), ~whole(carry));
  }

  private void instruction380(int pc) {
    long v0 = e;
    long v1 = d;
    push(v1, v0, -1L);
  }

  private void instruction381(int pc) {
    long v0 = read(pc + 1);
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction382(int pc) {
    long v0 = c;
    long v1 = b;
    long v2 = cx;
    long v3 = bx;
    b = v3;
    c = v2;
    bx = v1;
    cx = v0;
    long v4 = e;
    long v5 = d;
    long v6 = ex;
    long v7 = dx;
    d = v7;
    e = v6;
    dx = v5;
    ex = v4;
    long v8 = l;
    long v9 = h;
    long v10 = lx;
    long v11 = hx;
    h = v11;
    l = v10;
    hx = v9;
    lx = v8;
  }

  private void instruction383(int pc) {
    a = inEveryPlane(0xff);
  }

  private void instruction384(int pc) {
    push(inEveryPlane(pc + 3 >> 8), inEveryPlane(pc + 3), whole(carry));
  }

  private void instruction385(int pc) {
    long v0 = read(pc + 2);
    long v1 = read(pc + 3);
    b = v1;
    c = v0;
  }

  private void instruction386(int pc) {
    long v0 = read(pc + 2);
    b = v0;
  }

  private void instruction387(int pc) {
    long v0 = c;
    long v1 = b;
    long v2 = ixl;
    long v3 = ixh;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    ixh = v6;
    ixl = v4;
  }

  private void instruction388(int pc) {
    long v0 = read(pc + 2);
    c = v0;
  }

  private void instruction389(int pc) {
    long v0 = read(pc + 2);
    long v1 = read(pc + 3);
    d = v1;
    e = v0;
  }

  private void instruction390(int pc) {
    long v0 = read(pc + 2);
    d = v0;
  }

  private void instruction391(int pc) {
    long v0 = e;
    long v1 = d;
    long v2 = ixl;
    long v3 = ixh;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    ixh = v6;
    ixl = v4;
  }

  private void instruction392(int pc) {
    long v0 = read(pc + 2);
    e = v0;
  }

  private void instruction393(int pc) {
    long v0 = read(pc + 2);
    long v1 = read(pc + 3);
    ixh = v1;
    ixl = v0;
  }

  private void instruction394(int pc) {
    long v0 = ixl;
    long v1 = ixh;
    int at2 = at(read(pc + 3), read(pc + 2));
    store(at2, 0, v0, -1L);
    store(at2, 1, v1, -1L);
  }

  private void instruction395(int pc) {
    long v0 = ixl;
    long v1 = ixh;
    long v2 = add(v0, 0, EVERY_PLANE);
    ixh = add(v1, 0, carries(v0, 0, v2));
    ixl = v2;
  }

  private void instruction396(int pc) {
    long v0 = ixh;
    long v1 = add(v0, 0, EVERY_PLANE);
    ixh = v1;
  }

  private void instruction397(int pc) {
    long v0 = ixh;
    long v1 = sub(v0, 0, EVERY_PLANE);
    ixh = v1;
  }

  private void instruction398(int pc) {
    long v0 = read(pc + 2);
    ixh = v0;
  }

  private void instruction399(int pc) {
    long v0 = ixl;
    long v1 = ixh;
    long v2 = ixl;
    long v3 = ixh;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    ixh = v6;
    ixl = v4;
  }

  private void instruction400(int pc) {
    int at0 = at(read(pc + 3), read(pc + 2));
    long v1 = load(at0, 0);
    long v2 = load(at0, 1);
    ixh = v2;
    ixl = v1;
  }

  private void instruction401(int pc) {
    long v0 = ixl;
    long v1 = ixh;
    long v2 = sub(v0, 0, EVERY_PLANE);
    ixh = sub(v1, 0, borrows(v0, 0, v2));
    ixl = v2;
  }

  private void instruction402(int pc) {
    long v0 = ixl;
    long v1 = add(v0, 0, EVERY_PLANE);
    ixl = v1;
  }

  private void instruction403(int pc) {
    long v0 = ixl;
    long v1 = sub(v0, 0, EVERY_PLANE);
    ixl = v1;
  }

  private void instruction404(int pc) {
    long v0 = read(pc + 2);
    ixl = v0;
  }

  private void instruction405(int pc) {
    long v0 = a;
    int at1 = at(read(pc + 3), read(pc + 2));
    store(at1, 0, v0, -1L);
  }

  private void instruction406(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = add(v2, 0, EVERY_PLANE);
    store(at1, 0, v3, -1L);
  }

  private void instruction407(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = sub(v2, 0, EVERY_PLANE);
    store(at1, 0, v3, -1L);
  }

  private void instruction408(int pc) {
    long v0 = read(pc + 3);
    int at1 = walking(ixh, ixl, ix());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction409(int pc) {
    long v0 = inEveryPlane(sp());
    long v1 = inEveryPlane(sp() >> 8);
    long v2 = ixl;
    long v3 = ixh;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    ixh = v6;
    ixl = v4;
  }

  private void instruction410(int pc) {
    int at0 = at(read(pc + 3), read(pc + 2));
    long v1 = load(at0, 0);
    a = v1;
  }

  private void instruction411(int pc) {
    long v0 = read(pc + 2);
    a = v0;
  }

  private void instruction412(int pc) {
    long v0 = ixh;
    b = v0;
  }

  private void instruction413(int pc) {
    long v0 = ixl;
    b = v0;
  }

  private void instruction414(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    b = v2;
  }

  private void instruction415(int pc) {
    long v0 = ixh;
    c = v0;
  }

  private void instruction416(int pc) {
    long v0 = ixl;
    c = v0;
  }

  private void instruction417(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    c = v2;
  }

  private void instruction418(int pc) {
    long v0 = ixh;
    d = v0;
  }

  private void instruction419(int pc) {
    long v0 = ixl;
    d = v0;
  }

  private void instruction420(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    d = v2;
  }

  private void instruction421(int pc) {
    long v0 = ixh;
    e = v0;
  }

  private void instruction422(int pc) {
    long v0 = ixl;
    e = v0;
  }

  private void instruction423(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    e = v2;
  }

  private void instruction424(int pc) {
    long v0 = b;
    ixh = v0;
  }

  private void instruction425(int pc) {
    long v0 = c;
    ixh = v0;
  }

  private void instruction426(int pc) {
    long v0 = d;
    ixh = v0;
  }

  private void instruction427(int pc) {
    long v0 = e;
    ixh = v0;
  }

  private void instruction428(int pc) {
    long v0 = ixh;
    ixh = v0;
  }

  private void instruction429(int pc) {
    long v0 = ixl;
    ixh = v0;
  }

  private void instruction430(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    h = v2;
  }

  private void instruction431(int pc) {
    long v0 = a;
    ixh = v0;
  }

  private void instruction432(int pc) {
    long v0 = b;
    ixl = v0;
  }

  private void instruction433(int pc) {
    long v0 = c;
    ixl = v0;
  }

  private void instruction434(int pc) {
    long v0 = d;
    ixl = v0;
  }

  private void instruction435(int pc) {
    long v0 = e;
    ixl = v0;
  }

  private void instruction436(int pc) {
    long v0 = ixh;
    ixl = v0;
  }

  private void instruction437(int pc) {
    long v0 = ixl;
    ixl = v0;
  }

  private void instruction438(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    l = v2;
  }

  private void instruction439(int pc) {
    long v0 = a;
    ixl = v0;
  }

  private void instruction440(int pc) {
    long v0 = b;
    int at1 = walking(ixh, ixl, ix());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction441(int pc) {
    long v0 = c;
    int at1 = walking(ixh, ixl, ix());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction442(int pc) {
    long v0 = d;
    int at1 = walking(ixh, ixl, ix());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction443(int pc) {
    long v0 = e;
    int at1 = walking(ixh, ixl, ix());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction444(int pc) {
    long v0 = h;
    int at1 = walking(ixh, ixl, ix());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction445(int pc) {
    long v0 = l;
    int at1 = walking(ixh, ixl, ix());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction446(int pc) {
    long v0 = a;
    int at1 = walking(ixh, ixl, ix());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction447(int pc) {
    long v0 = ixh;
    a = v0;
  }

  private void instruction448(int pc) {
    long v0 = ixl;
    a = v0;
  }

  private void instruction449(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    a = v2;
  }

  private void instruction450(int pc) {
    long v0 = ixh;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction451(int pc) {
    long v0 = ixl;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction452(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = add(a, v2, 0);
    carry = carries(a, v2, v3);
    a = v3;
  }

  private void instruction453(int pc) {
    long v0 = ixh;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction454(int pc) {
    long v0 = ixl;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction455(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = add(a, v2, carry);
    carry = carries(a, v2, v3);
    a = v3;
  }

  private void instruction456(int pc) {
    long v0 = ixh;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction457(int pc) {
    long v0 = ixl;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction458(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = sub(a, v2, 0);
    carry = borrows(a, v2, v3);
    a = v3;
  }

  private void instruction459(int pc) {
    long v0 = ixh;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction460(int pc) {
    long v0 = ixl;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction461(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = sub(a, v2, carry);
    carry = borrows(a, v2, v3);
    a = v3;
  }

  private void instruction462(int pc) {
    long v0 = ixh;
    a = a & v0;
    carry = 0;
  }

  private void instruction463(int pc) {
    long v0 = ixl;
    a = a & v0;
    carry = 0;
  }

  private void instruction464(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    a = a & v2;
    carry = 0;
  }

  private void instruction465(int pc) {
    long v0 = ixh;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction466(int pc) {
    long v0 = ixl;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction467(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    a = a ^ v2;
    carry = 0;
  }

  private void instruction468(int pc) {
    long v0 = ixh;
    a = a | v0;
    carry = 0;
  }

  private void instruction469(int pc) {
    long v0 = ixl;
    a = a | v0;
    carry = 0;
  }

  private void instruction470(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    a = a | v2;
    carry = 0;
  }

  private void instruction471(int pc) {
    long v0 = ixh;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction472(int pc) {
    long v0 = ixl;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction473(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = sub(a, v2, 0);
    carry = borrows(a, v2, v3);
  }

  private void instruction474(int pc) {
    push(inEveryPlane(pc + 4 >> 8), inEveryPlane(pc + 4), machineFlag(64) ? 0L : -1L);
  }

  private void instruction475(int pc) {
    long v0 = read(pc + 2);
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction476(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction477(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction478(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction479(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction480(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction481(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction482(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction483(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction484(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction485(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction486(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction487(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction488(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction489(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction490(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction491(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction492(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction493(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction494(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction495(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction496(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction497(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction498(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction499(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction500(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction501(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction502(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction503(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction504(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction505(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction506(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction507(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction508(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction509(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction510(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction511(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction512(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction513(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction514(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction515(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction516(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction517(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction518(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction519(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction520(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction521(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction522(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction523(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction524(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction525(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction526(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction527(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction528(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction529(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction530(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction531(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction532(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction533(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction534(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction535(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction536(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction537(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction538(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction539(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction540(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction541(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction542(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction543(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction544(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction545(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction546(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
  }

  private void instruction547(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction548(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction549(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction550(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction551(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction552(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction553(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction554(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
  }

  private void instruction555(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction556(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction557(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction558(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction559(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction560(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction561(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction562(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
  }

  private void instruction563(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction564(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction565(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction566(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction567(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction568(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction569(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction570(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
  }

  private void instruction571(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction572(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction573(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction574(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction575(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction576(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction577(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction578(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
  }

  private void instruction579(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction580(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction581(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction582(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction583(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction584(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction585(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction586(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
  }

  private void instruction587(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction588(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction589(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction590(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction591(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction592(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction593(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction594(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
  }

  private void instruction595(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction596(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction597(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction598(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction599(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction600(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction601(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction602(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
  }

  private void instruction603(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction604(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction605(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction606(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction607(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction608(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction609(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction610(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
  }

  private void instruction611(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction612(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction613(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction614(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction615(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction616(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction617(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction618(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
  }

  private void instruction619(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction620(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction621(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction622(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction623(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction624(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction625(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction626(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
  }

  private void instruction627(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction628(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction629(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction630(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction631(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction632(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction633(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction634(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
  }

  private void instruction635(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction636(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction637(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction638(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction639(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction640(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction641(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction642(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
  }

  private void instruction643(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction644(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction645(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction646(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction647(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction648(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction649(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction650(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
  }

  private void instruction651(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction652(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction653(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction654(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction655(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction656(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction657(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction658(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
  }

  private void instruction659(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction660(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction661(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction662(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction663(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction664(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction665(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction666(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
  }

  private void instruction667(int pc) {
    int at0 = walking(ixh, ixl, ix());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction668(int pc) {
    push(inEveryPlane(pc + 4 >> 8), inEveryPlane(pc + 4), machineFlag(64) ? -1L : 0L);
  }

  private void instruction669(int pc) {
    push(inEveryPlane(pc + 4 >> 8), inEveryPlane(pc + 4), -1L);
  }

  private void instruction670(int pc) {
    long v0 = read(pc + 2);
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction671(int pc) {
    push(inEveryPlane(pc + 4 >> 8), inEveryPlane(pc + 4), ~whole(carry));
  }

  private void instruction672(int pc) {
    long v0 = read(pc + 2);
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction673(int pc) {
    push(inEveryPlane(pc + 4 >> 8), inEveryPlane(pc + 4), whole(carry));
  }

  private void instruction674(int pc) {
    long v0 = read(pc + 2);
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction675(int pc) {
    long v0 = load(sp(), 0);
    long v1 = load(sp(), 1);
    ixh = v1;
    ixl = v0;
  }

  private void instruction676(int pc) {
    int at0 = sp();
    long v1 = load(at0, 0);
    long v2 = load(at0, 1);
    long v3 = ixl;
    long v4 = ixh;
    int at5 = sp();
    store(at5, 1, v4, -1L);
    store(at5, 0, v3, -1L);
    ixh = v2;
    ixl = v1;
  }

  private void instruction677(int pc) {
    push(inEveryPlane(pc + 4 >> 8), inEveryPlane(pc + 4), machineFlag(4) ? 0L : -1L);
  }

  private void instruction678(int pc) {
    long v0 = ixl;
    long v1 = ixh;
    push(v1, v0, -1L);
  }

  private void instruction679(int pc) {
    long v0 = read(pc + 2);
    a = a & v0;
    carry = 0;
  }

  private void instruction680(int pc) {
    long v0 = e;
    long v1 = d;
    long v2 = l;
    long v3 = h;
    d = v3;
    e = v2;
    h = v1;
    l = v0;
  }

  private void instruction681(int pc) {
    push(inEveryPlane(pc + 4 >> 8), inEveryPlane(pc + 4), machineFlag(4) ? -1L : 0L);
  }

  private void instruction682(int pc) {
    long v0 = read(pc + 2);
    a = a ^ v0;
    carry = 0;
  }

  private void instruction683(int pc) {
    long v0 = load(sp(), 0);
    long v1 = load(sp(), 1);
    a = v1;
    carry = v0 & EVERY_PLANE;
  }

  private void instruction684(int pc) {
    push(inEveryPlane(pc + 4 >> 8), inEveryPlane(pc + 4), machineFlag(128) ? 0L : -1L);
  }

  private void instruction685(int pc) {
    long v0 = flags();
    long v1 = a;
    push(v1, v0, -1L);
  }

  private void instruction686(int pc) {
    long v0 = read(pc + 2);
    a = a | v0;
    carry = 0;
  }

  private void instruction687(int pc) {
    push(inEveryPlane(pc + 4 >> 8), inEveryPlane(pc + 4), machineFlag(128) ? -1L : 0L);
  }

  private void instruction688(int pc) {
    long v0 = read(pc + 2);
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction689(int pc) {
    long v0 = read(pc + 1);
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction690(int pc) {
    long v0 = load(sp(), 0);
    long v1 = load(sp(), 1);
    h = v1;
    l = v0;
  }

  private void instruction691(int pc) {
    int at0 = sp();
    long v1 = load(at0, 0);
    long v2 = load(at0, 1);
    long v3 = l;
    long v4 = h;
    int at5 = sp();
    store(at5, 1, v4, -1L);
    store(at5, 0, v3, -1L);
    h = v2;
    l = v1;
  }

  private void instruction692(int pc) {
    push(inEveryPlane(pc + 3 >> 8), inEveryPlane(pc + 3), machineFlag(4) ? 0L : -1L);
  }

  private void instruction693(int pc) {
    long v0 = l;
    long v1 = h;
    push(v1, v0, -1L);
  }

  private void instruction694(int pc) {
    long v0 = read(pc + 1);
    a = a & v0;
    carry = 0;
  }

  private void instruction695(int pc) {
    push(inEveryPlane(pc + 3 >> 8), inEveryPlane(pc + 3), machineFlag(4) ? -1L : 0L);
  }

  private void instruction696(int pc) {
    b = inEveryPlane(0xff);
  }

  private void instruction697(int pc) {
    long v0 = c;
    long v1 = b;
    long v2 = l;
    long v3 = h;
    long v4 = sub(v2, v0, carry);
    long v5 = borrows(v2, v0, v4);
    long v6 = sub(v3, v1, v5);
    carry = borrows(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction698(int pc) {
    long v0 = c;
    long v1 = b;
    int at2 = at(read(pc + 3), read(pc + 2));
    store(at2, 0, v0, -1L);
    store(at2, 1, v1, -1L);
  }

  private void instruction699(int pc) {
    long v0 = a;
    long v1 = borrows(0, v0, sub(0, v0, 0));
    long v2 = sub(0, v0, 0);
    a = v2;
    carry = v1;
  }

  private void instruction700(int pc) {
    c = inEveryPlane(0xff);
  }

  private void instruction701(int pc) {
    long v0 = c;
    long v1 = b;
    long v2 = l;
    long v3 = h;
    long v4 = add(v2, v0, carry);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction702(int pc) {
    int at0 = at(read(pc + 3), read(pc + 2));
    long v1 = load(at0, 0);
    long v2 = load(at0, 1);
    b = v2;
    c = v1;
  }

  private void instruction703(int pc) {
    d = inEveryPlane(0xff);
  }

  private void instruction704(int pc) {
    long v0 = e;
    long v1 = d;
    long v2 = l;
    long v3 = h;
    long v4 = sub(v2, v0, carry);
    long v5 = borrows(v2, v0, v4);
    long v6 = sub(v3, v1, v5);
    carry = borrows(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction705(int pc) {
    long v0 = e;
    long v1 = d;
    int at2 = at(read(pc + 3), read(pc + 2));
    store(at2, 0, v0, -1L);
    store(at2, 1, v1, -1L);
  }

  private void instruction706(int pc) {
    long v0 = interrupt();
    a = v0;
  }

  private void instruction707(int pc) {
    e = inEveryPlane(0xff);
  }

  private void instruction708(int pc) {
    long v0 = e;
    long v1 = d;
    long v2 = l;
    long v3 = h;
    long v4 = add(v2, v0, carry);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction709(int pc) {
    int at0 = at(read(pc + 3), read(pc + 2));
    long v1 = load(at0, 0);
    long v2 = load(at0, 1);
    d = v2;
    e = v1;
  }

  private void instruction710(int pc) {
    a = refreshed();
  }

  private void instruction711(int pc) {
    h = inEveryPlane(0xff);
  }

  private void instruction712(int pc) {
    long v0 = l;
    long v1 = h;
    long v2 = l;
    long v3 = h;
    long v4 = sub(v2, v0, carry);
    long v5 = borrows(v2, v0, v4);
    long v6 = sub(v3, v1, v5);
    carry = borrows(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction713(int pc) {
    long v0 = l;
    long v1 = h;
    int at2 = at(read(pc + 3), read(pc + 2));
    store(at2, 0, v0, -1L);
    store(at2, 1, v1, -1L);
  }

  private void instruction714(int pc) {
    int at0 = at(h, l);
    long v1 = load(at0, 0);
    store(at0, 0, rrdByte(a, v1), -1L);
    a = rrdA(a, v1);
  }

  private void instruction715(int pc) {
    l = inEveryPlane(0xff);
  }

  private void instruction716(int pc) {
    long v0 = l;
    long v1 = h;
    long v2 = l;
    long v3 = h;
    long v4 = add(v2, v0, carry);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction717(int pc) {
    int at0 = at(read(pc + 3), read(pc + 2));
    long v1 = load(at0, 0);
    long v2 = load(at0, 1);
    h = v2;
    l = v1;
  }

  private void instruction718(int pc) {
    int at0 = at(h, l);
    long v1 = load(at0, 0);
    store(at0, 0, rldByte(a, v1), -1L);
    a = rldA(a, v1);
  }

  private void instruction719(int pc) {
    long v0 = inEveryPlane(sp());
    long v1 = inEveryPlane(sp() >> 8);
    long v2 = l;
    long v3 = h;
    long v4 = sub(v2, v0, carry);
    long v5 = borrows(v2, v0, v4);
    long v6 = sub(v3, v1, v5);
    carry = borrows(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction720(int pc) {
    long v0 = inEveryPlane(sp());
    long v1 = inEveryPlane(sp() >> 8);
    int at2 = at(read(pc + 3), read(pc + 2));
    store(at2, 0, v0, -1L);
    store(at2, 1, v1, -1L);
  }

  private void instruction721(int pc) {
    long v0 = inEveryPlane(sp());
    long v1 = inEveryPlane(sp() >> 8);
    long v2 = l;
    long v3 = h;
    long v4 = add(v2, v0, carry);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    h = v6;
    l = v4;
  }

  private void instruction722(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    int at2 = walking(d, e, de());
    store(at2, 0, v1, -1L);
    long v3 = l;
    long v4 = h;
    long v5 = add(v3, 0, EVERY_PLANE);
    h = add(v4, 0, carries(v3, 0, v5));
    l = v5;
    long v6 = e;
    long v7 = d;
    long v8 = add(v6, 0, EVERY_PLANE);
    d = add(v7, 0, carries(v6, 0, v8));
    e = v8;
    long v9 = c;
    long v10 = b;
    long v11 = sub(v9, 0, EVERY_PLANE);
    b = sub(v10, 0, borrows(v9, 0, v11));
    c = v11;
  }

  private void instruction723(int pc) {
    long v0 = c;
    long v1 = b;
    long v2 = sub(v0, 0, EVERY_PLANE);
    b = sub(v1, 0, borrows(v0, 0, v2));
    c = v2;
    long v3 = l;
    long v4 = h;
    long v5 = add(v3, 0, EVERY_PLANE);
    h = add(v4, 0, carries(v3, 0, v5));
    l = v5;
  }

  private void instruction724(int pc) {
    int at0 = walking(h, l, hl());
    store(at0, 0, inEveryPlane(0xff), -1L);
    long v1 = l;
    long v2 = h;
    long v3 = add(v1, 0, EVERY_PLANE);
    h = add(v2, 0, carries(v1, 0, v3));
    l = v3;
    b = sub(b, 0, EVERY_PLANE);
    long v4 = c ^ inEveryPlane(0xff);
    carry = borrows(0, v4, sub(0, v4, 0));
  }

  private void instruction725(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    b = sub(b, 0, EVERY_PLANE);
    long v2 = l;
    long v3 = h;
    long v4 = add(v2, 0, EVERY_PLANE);
    h = add(v3, 0, carries(v2, 0, v4));
    l = v4;
    carry = carries(v1, l, add(v1, l, 0));
  }

  private void instruction726(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    int at2 = walking(d, e, de());
    store(at2, 0, v1, -1L);
    long v3 = l;
    long v4 = h;
    long v5 = sub(v3, 0, EVERY_PLANE);
    h = sub(v4, 0, borrows(v3, 0, v5));
    l = v5;
    long v6 = e;
    long v7 = d;
    long v8 = sub(v6, 0, EVERY_PLANE);
    d = sub(v7, 0, borrows(v6, 0, v8));
    e = v8;
    long v9 = c;
    long v10 = b;
    long v11 = sub(v9, 0, EVERY_PLANE);
    b = sub(v10, 0, borrows(v9, 0, v11));
    c = v11;
  }

  private void instruction727(int pc) {
    long v0 = c;
    long v1 = b;
    long v2 = sub(v0, 0, EVERY_PLANE);
    b = sub(v1, 0, borrows(v0, 0, v2));
    c = v2;
    long v3 = l;
    long v4 = h;
    long v5 = sub(v3, 0, EVERY_PLANE);
    h = sub(v4, 0, borrows(v3, 0, v5));
    l = v5;
  }

  private void instruction728(int pc) {
    int at0 = walking(h, l, hl());
    store(at0, 0, inEveryPlane(0xff), -1L);
    long v1 = l;
    long v2 = h;
    long v3 = sub(v1, 0, EVERY_PLANE);
    h = sub(v2, 0, borrows(v1, 0, v3));
    l = v3;
    b = sub(b, 0, EVERY_PLANE);
    long v4 = c ^ inEveryPlane(1);
    carry = borrows(0, v4, sub(0, v4, 0));
  }

  private void instruction729(int pc) {
    int at0 = walking(h, l, hl());
    long v1 = load(at0, 0);
    b = sub(b, 0, EVERY_PLANE);
    long v2 = l;
    long v3 = h;
    long v4 = sub(v2, 0, EVERY_PLANE);
    h = sub(v3, 0, borrows(v2, 0, v4));
    l = v4;
    carry = carries(v1, l, add(v1, l, 0));
  }

  private void instruction730(int pc) {
    long v0 = read(pc + 1);
    a = a ^ v0;
    carry = 0;
  }

  private void instruction731(int pc) {
    push(inEveryPlane(pc + 3 >> 8), inEveryPlane(pc + 3), machineFlag(128) ? 0L : -1L);
  }

  private void instruction732(int pc) {
    long v0 = read(pc + 1);
    a = a | v0;
    carry = 0;
  }

  private void instruction733(int pc) {
    push(inEveryPlane(pc + 3 >> 8), inEveryPlane(pc + 3), machineFlag(128) ? -1L : 0L);
  }

  private void instruction734(int pc) {
    long v0 = c;
    long v1 = b;
    long v2 = iyl;
    long v3 = iyh;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    iyh = v6;
    iyl = v4;
  }

  private void instruction735(int pc) {
    long v0 = e;
    long v1 = d;
    long v2 = iyl;
    long v3 = iyh;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    iyh = v6;
    iyl = v4;
  }

  private void instruction736(int pc) {
    long v0 = read(pc + 2);
    long v1 = read(pc + 3);
    iyh = v1;
    iyl = v0;
  }

  private void instruction737(int pc) {
    long v0 = iyl;
    long v1 = iyh;
    int at2 = at(read(pc + 3), read(pc + 2));
    store(at2, 0, v0, -1L);
    store(at2, 1, v1, -1L);
  }

  private void instruction738(int pc) {
    long v0 = iyl;
    long v1 = iyh;
    long v2 = add(v0, 0, EVERY_PLANE);
    iyh = add(v1, 0, carries(v0, 0, v2));
    iyl = v2;
  }

  private void instruction739(int pc) {
    long v0 = iyh;
    long v1 = add(v0, 0, EVERY_PLANE);
    iyh = v1;
  }

  private void instruction740(int pc) {
    long v0 = iyh;
    long v1 = sub(v0, 0, EVERY_PLANE);
    iyh = v1;
  }

  private void instruction741(int pc) {
    long v0 = read(pc + 2);
    iyh = v0;
  }

  private void instruction742(int pc) {
    long v0 = iyl;
    long v1 = iyh;
    long v2 = iyl;
    long v3 = iyh;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    iyh = v6;
    iyl = v4;
  }

  private void instruction743(int pc) {
    int at0 = at(read(pc + 3), read(pc + 2));
    long v1 = load(at0, 0);
    long v2 = load(at0, 1);
    iyh = v2;
    iyl = v1;
  }

  private void instruction744(int pc) {
    long v0 = iyl;
    long v1 = iyh;
    long v2 = sub(v0, 0, EVERY_PLANE);
    iyh = sub(v1, 0, borrows(v0, 0, v2));
    iyl = v2;
  }

  private void instruction745(int pc) {
    long v0 = iyl;
    long v1 = add(v0, 0, EVERY_PLANE);
    iyl = v1;
  }

  private void instruction746(int pc) {
    long v0 = iyl;
    long v1 = sub(v0, 0, EVERY_PLANE);
    iyl = v1;
  }

  private void instruction747(int pc) {
    long v0 = read(pc + 2);
    iyl = v0;
  }

  private void instruction748(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = add(v2, 0, EVERY_PLANE);
    store(at1, 0, v3, -1L);
  }

  private void instruction749(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = sub(v2, 0, EVERY_PLANE);
    store(at1, 0, v3, -1L);
  }

  private void instruction750(int pc) {
    long v0 = read(pc + 3);
    int at1 = walking(iyh, iyl, iy());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction751(int pc) {
    long v0 = inEveryPlane(sp());
    long v1 = inEveryPlane(sp() >> 8);
    long v2 = iyl;
    long v3 = iyh;
    long v4 = add(v2, v0, 0);
    long v5 = carries(v2, v0, v4);
    long v6 = add(v3, v1, v5);
    carry = carries(v3, v1, v6);
    iyh = v6;
    iyl = v4;
  }

  private void instruction752(int pc) {
    long v0 = iyh;
    b = v0;
  }

  private void instruction753(int pc) {
    long v0 = iyl;
    b = v0;
  }

  private void instruction754(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    b = v2;
  }

  private void instruction755(int pc) {
    long v0 = iyh;
    c = v0;
  }

  private void instruction756(int pc) {
    long v0 = iyl;
    c = v0;
  }

  private void instruction757(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    c = v2;
  }

  private void instruction758(int pc) {
    long v0 = iyh;
    d = v0;
  }

  private void instruction759(int pc) {
    long v0 = iyl;
    d = v0;
  }

  private void instruction760(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    d = v2;
  }

  private void instruction761(int pc) {
    long v0 = iyh;
    e = v0;
  }

  private void instruction762(int pc) {
    long v0 = iyl;
    e = v0;
  }

  private void instruction763(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    e = v2;
  }

  private void instruction764(int pc) {
    long v0 = b;
    iyh = v0;
  }

  private void instruction765(int pc) {
    long v0 = c;
    iyh = v0;
  }

  private void instruction766(int pc) {
    long v0 = d;
    iyh = v0;
  }

  private void instruction767(int pc) {
    long v0 = e;
    iyh = v0;
  }

  private void instruction768(int pc) {
    long v0 = iyh;
    iyh = v0;
  }

  private void instruction769(int pc) {
    long v0 = iyl;
    iyh = v0;
  }

  private void instruction770(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    h = v2;
  }

  private void instruction771(int pc) {
    long v0 = a;
    iyh = v0;
  }

  private void instruction772(int pc) {
    long v0 = b;
    iyl = v0;
  }

  private void instruction773(int pc) {
    long v0 = c;
    iyl = v0;
  }

  private void instruction774(int pc) {
    long v0 = d;
    iyl = v0;
  }

  private void instruction775(int pc) {
    long v0 = e;
    iyl = v0;
  }

  private void instruction776(int pc) {
    long v0 = iyh;
    iyl = v0;
  }

  private void instruction777(int pc) {
    long v0 = iyl;
    iyl = v0;
  }

  private void instruction778(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    l = v2;
  }

  private void instruction779(int pc) {
    long v0 = a;
    iyl = v0;
  }

  private void instruction780(int pc) {
    long v0 = b;
    int at1 = walking(iyh, iyl, iy());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction781(int pc) {
    long v0 = c;
    int at1 = walking(iyh, iyl, iy());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction782(int pc) {
    long v0 = d;
    int at1 = walking(iyh, iyl, iy());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction783(int pc) {
    long v0 = e;
    int at1 = walking(iyh, iyl, iy());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction784(int pc) {
    long v0 = h;
    int at1 = walking(iyh, iyl, iy());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction785(int pc) {
    long v0 = l;
    int at1 = walking(iyh, iyl, iy());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction786(int pc) {
    long v0 = a;
    int at1 = walking(iyh, iyl, iy());
    int at2 = displaced(at1, read(pc + 2));
    store(at2, 0, v0, -1L);
  }

  private void instruction787(int pc) {
    long v0 = iyh;
    a = v0;
  }

  private void instruction788(int pc) {
    long v0 = iyl;
    a = v0;
  }

  private void instruction789(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    a = v2;
  }

  private void instruction790(int pc) {
    long v0 = iyh;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction791(int pc) {
    long v0 = iyl;
    long v1 = add(a, v0, 0);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction792(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = add(a, v2, 0);
    carry = carries(a, v2, v3);
    a = v3;
  }

  private void instruction793(int pc) {
    long v0 = iyh;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction794(int pc) {
    long v0 = iyl;
    long v1 = add(a, v0, carry);
    carry = carries(a, v0, v1);
    a = v1;
  }

  private void instruction795(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = add(a, v2, carry);
    carry = carries(a, v2, v3);
    a = v3;
  }

  private void instruction796(int pc) {
    long v0 = iyh;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction797(int pc) {
    long v0 = iyl;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction798(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = sub(a, v2, 0);
    carry = borrows(a, v2, v3);
    a = v3;
  }

  private void instruction799(int pc) {
    long v0 = iyh;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction800(int pc) {
    long v0 = iyl;
    long v1 = sub(a, v0, carry);
    carry = borrows(a, v0, v1);
    a = v1;
  }

  private void instruction801(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = sub(a, v2, carry);
    carry = borrows(a, v2, v3);
    a = v3;
  }

  private void instruction802(int pc) {
    long v0 = iyh;
    a = a & v0;
    carry = 0;
  }

  private void instruction803(int pc) {
    long v0 = iyl;
    a = a & v0;
    carry = 0;
  }

  private void instruction804(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    a = a & v2;
    carry = 0;
  }

  private void instruction805(int pc) {
    long v0 = iyh;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction806(int pc) {
    long v0 = iyl;
    a = a ^ v0;
    carry = 0;
  }

  private void instruction807(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    a = a ^ v2;
    carry = 0;
  }

  private void instruction808(int pc) {
    long v0 = iyh;
    a = a | v0;
    carry = 0;
  }

  private void instruction809(int pc) {
    long v0 = iyl;
    a = a | v0;
    carry = 0;
  }

  private void instruction810(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    a = a | v2;
    carry = 0;
  }

  private void instruction811(int pc) {
    long v0 = iyh;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction812(int pc) {
    long v0 = iyl;
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }

  private void instruction813(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = sub(a, v2, 0);
    carry = borrows(a, v2, v3);
  }

  private void instruction814(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction815(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction816(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction817(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction818(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction819(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction820(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction821(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction822(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction823(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction824(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction825(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction826(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction827(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction828(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction829(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, bottom(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction830(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction831(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction832(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction833(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction834(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction835(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction836(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction837(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction838(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction839(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction840(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction841(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction842(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction843(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction844(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction845(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, carry);
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction846(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction847(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction848(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction849(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction850(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction851(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction852(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction853(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction854(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction855(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction856(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction857(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction858(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction859(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction860(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction861(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, top(v2));
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction862(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction863(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction864(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction865(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction866(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction867(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction868(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction869(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = top(v2);
    long v4 = shiftedLeft(v2, EVERY_PLANE);
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction870(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    b = v4;
  }

  private void instruction871(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    c = v4;
  }

  private void instruction872(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    d = v4;
  }

  private void instruction873(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    e = v4;
  }

  private void instruction874(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    h = v4;
  }

  private void instruction875(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    l = v4;
  }

  private void instruction876(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
  }

  private void instruction877(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = bottom(v2);
    long v4 = shiftedRight(v2, 0);
    store(at1, 0, v4, -1L);
    carry = v3;
    a = v4;
  }

  private void instruction878(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction879(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction880(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction881(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction882(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction883(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction884(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
  }

  private void instruction885(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(254);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction886(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction887(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction888(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction889(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction890(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction891(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction892(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
  }

  private void instruction893(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(253);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction894(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction895(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction896(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction897(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction898(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction899(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction900(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
  }

  private void instruction901(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(251);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction902(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction903(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction904(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction905(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction906(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction907(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction908(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
  }

  private void instruction909(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(247);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction910(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction911(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction912(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction913(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction914(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction915(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction916(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
  }

  private void instruction917(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(239);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction918(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction919(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction920(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction921(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction922(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction923(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction924(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
  }

  private void instruction925(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(223);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction926(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction927(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction928(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction929(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction930(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction931(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction932(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
  }

  private void instruction933(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(191);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction934(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction935(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction936(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction937(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction938(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction939(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction940(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
  }

  private void instruction941(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 & inEveryPlane(127);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction942(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction943(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction944(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction945(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction946(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction947(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction948(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
  }

  private void instruction949(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(1);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction950(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction951(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction952(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction953(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction954(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction955(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction956(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
  }

  private void instruction957(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(2);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction958(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction959(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction960(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction961(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction962(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction963(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction964(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
  }

  private void instruction965(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(4);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction966(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction967(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction968(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction969(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction970(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction971(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction972(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
  }

  private void instruction973(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(8);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction974(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction975(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction976(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction977(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction978(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction979(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction980(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
  }

  private void instruction981(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(16);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction982(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction983(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction984(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction985(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction986(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction987(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction988(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
  }

  private void instruction989(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(32);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction990(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction991(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction992(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction993(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction994(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction995(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction996(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
  }

  private void instruction997(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(64);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction998(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    b = v3;
  }

  private void instruction999(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    c = v3;
  }

  private void instruction1000(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    d = v3;
  }

  private void instruction1001(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    e = v3;
  }

  private void instruction1002(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    h = v3;
  }

  private void instruction1003(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    l = v3;
  }

  private void instruction1004(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
  }

  private void instruction1005(int pc) {
    int at0 = walking(iyh, iyl, iy());
    int at1 = displaced(at0, read(pc + 2));
    long v2 = load(at1, 0);
    long v3 = v2 | inEveryPlane(128);
    store(at1, 0, v3, -1L);
    a = v3;
  }

  private void instruction1006(int pc) {
    long v0 = load(sp(), 0);
    long v1 = load(sp(), 1);
    iyh = v1;
    iyl = v0;
  }

  private void instruction1007(int pc) {
    int at0 = sp();
    long v1 = load(at0, 0);
    long v2 = load(at0, 1);
    long v3 = iyl;
    long v4 = iyh;
    int at5 = sp();
    store(at5, 1, v4, -1L);
    store(at5, 0, v3, -1L);
    iyh = v2;
    iyl = v1;
  }

  private void instruction1008(int pc) {
    long v0 = iyl;
    long v1 = iyh;
    push(v1, v0, -1L);
  }

  private void instruction1009(int pc) {
    long v0 = read(pc + 1);
    long v1 = sub(a, v0, 0);
    carry = borrows(a, v0, v1);
  }
}
